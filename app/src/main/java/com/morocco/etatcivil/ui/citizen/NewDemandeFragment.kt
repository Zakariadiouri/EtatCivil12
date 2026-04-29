package com.morocco.etatcivil.ui.citizen

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.morocco.etatcivil.databinding.FragmentNewDemandeBinding
import com.morocco.etatcivil.model.Demande
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.utils.GlideHelper
import com.morocco.etatcivil.utils.OcrHelper
import com.morocco.etatcivil.utils.ValidationUtils
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.utils.snackbar
import com.morocco.etatcivil.utils.toast
import com.morocco.etatcivil.viewmodel.DemandeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Fragment for creating a new birth certificate request.
 * Supports manual entry, CIN image upload, and automatic OCR field population.
 */
class NewDemandeFragment : Fragment() {

    private lateinit var photoUri: Uri

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedImageUri = photoUri
            GlideHelper.loadCinImage(requireContext(), photoUri.toString(), binding.ivCin)
            binding.ivCin.show()
            uploadAndScanImage(photoUri)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openCamera()
        else toast("Permission caméra refusée")
    }
    private var _binding: FragmentNewDemandeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DemandeViewModel by activityViewModels()
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                GlideHelper.loadCinImage(requireContext(), uri.toString(), binding.ivCin)
                binding.ivCin.show()
                uploadAndScanImage(uri)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewDemandeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }
    private fun openCamera() {
        val photoFile = java.io.File.createTempFile(
            "CIN_${System.currentTimeMillis()}",
            ".jpg",
            requireContext().cacheDir
        )
        photoUri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )
        cameraLauncher.launch(photoUri)
    }

    private fun setupListeners() {
        // زر الگالري — كيبقى كما هو
        binding.btnUploadCin.setOnClickListener {
            openImagePicker()
        }

        // زر Scanner — دابا يفتح الكاميرا مباشرة 📷
        binding.btnScanCin.setOnClickListener {
            when {
                requireContext().checkSelfPermission(
                    android.Manifest.permission.CAMERA
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                    openCamera()
                }
                else -> {
                    permissionLauncher.launch(android.Manifest.permission.CAMERA)
                }
            }
        }

        binding.btnSubmit.setOnClickListener { submitDemande() }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        imagePickerLauncher.launch(intent)
    }

    private fun uploadAndScanImage(uri: Uri) {
        // Upload to Firebase Storage
        viewModel.uploadCinImage(uri)

        // Run OCR on the image
        binding.progressOcr.show()
        binding.btnScanCin.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                val rawText = OcrHelper.extractText(bitmap)
                val parsedData = rawText?.let { OcrHelper.parseCinData(it) } ?: emptyMap()

                withContext(Dispatchers.Main) {
                    viewModel.setOcrData(parsedData)
                    binding.progressOcr.hide()
                    binding.btnScanCin.isEnabled = true
                    if (parsedData.isNotEmpty()) {
                        toast("Données CIN extraites avec succès!")
                    } else {
                        toast("Scan incomplet. Veuillez remplir manuellement.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressOcr.hide()
                    binding.btnScanCin.isEnabled = true
                    toast("Erreur OCR: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun submitDemande() {
        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val dateNaissance = binding.etDateNaissance.text.toString().trim()
        val nomPere = binding.etNomPere.text.toString().trim()
        val nomMere = binding.etNomMere.text.toString().trim()
        val lieuNaissance = binding.etLieuNaissance.text.toString().trim()
        val copies = binding.etCopies.text.toString().toIntOrNull() ?: 1

        val error = ValidationUtils.validateDemandeForm(nom, prenom, dateNaissance, nomPere, nomMere)
        if (error != null) {
            binding.root.snackbar(error)
            return
        }

        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val demande = Demande(
            nom = nom,
            prenom = prenom,
            dateNaissance = dateNaissance,
            lieuNaissance = lieuNaissance,
            nomPere = nomPere,
            nomMere = nomMere,
            copies = copies,
            userId = currentUser.uid,
            userEmail = currentUser.email ?: ""
        )
        viewModel.createDemande(demande)
    }

    private fun setupObservers() {
        viewModel.ocrData.observe(viewLifecycleOwner) { data ->
            data["nom"]?.let { binding.etNom.setText(it) }
            data["prenom"]?.let { binding.etPrenom.setText(it) }
            data["dateNaissance"]?.let { binding.etDateNaissance.setText(it) }
            data["nomPere"]?.let { binding.etNomPere.setText(it) }
            data["nomMere"]?.let { binding.etNomMere.setText(it) }
            data["lieuNaissance"]?.let { binding.etLieuNaissance.setText(it) }
            data["cinNumber"]?.let { binding.etCinNumber.setText(it) }
        }

        viewModel.uploadState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressUpload.show()
                is Resource.Success -> {
                    binding.progressUpload.hide()
                    binding.tvUploadStatus.text = "✓ Image téléchargée"
                    binding.tvUploadStatus.show()
                }
                is Resource.Error -> {
                    binding.progressUpload.hide()
                    toast("Erreur upload: ${resource.message}")
                }
            }
        }

        viewModel.createState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnSubmit.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    toast("Demande soumise avec succès!")
                    viewModel.resetCreateState()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnSubmit.isEnabled = true
                    binding.root.snackbar(resource.message)
                }
                null -> { /* idle */ }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
