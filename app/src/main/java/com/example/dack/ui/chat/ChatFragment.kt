package com.example.dack.ui.chat

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar

import com.example.dack.R
import com.example.dack.adapter.ChatAdapter
import com.example.dack.databinding.FragmentChatBinding
import com.example.dack.model.Category
import com.example.dack.repository.Repository
import com.example.dack.viewmodel.ChatViewModel
import com.example.dack.viewmodel.ChatViewModelFactory

import java.util.*

class ChatFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ChatViewModel
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var textToSpeech: TextToSpeech
    private var selectedCategory = Category.MATH.displayName

    private val voiceInputLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (!spokenText.isNullOrEmpty()) {
                binding.editTextQuestion.setText(spokenText)
                binding.editTextQuestion.setSelection(spokenText.length)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbarAndMenu()

        val repository = Repository(requireContext())
        viewModel = ViewModelProvider(this, ChatViewModelFactory(repository))[ChatViewModel::class.java]

        setupCategories()
        setupRecyclerView()
        setupQuickSuggestions()
        setupListeners()
        setupObservers()

        textToSpeech = TextToSpeech(requireContext(), this)
        viewModel.loadMessages()
    }

    private fun setupToolbarAndMenu() {
        val appCompatActivity = activity as AppCompatActivity
        appCompatActivity.setSupportActionBar(appCompatActivity.findViewById(R.id.toolbar))
        appCompatActivity.supportActionBar?.setDisplayHomeAsUpEnabled(false)
        appCompatActivity.supportActionBar?.title = getString(R.string.app_name_tutor)

        // Khai báo Menu theo chuẩn mới của AndroidX (thay cho setHasOptionsMenu)
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_history -> {
                        findNavController().navigate(R.id.action_chat_to_history)
                        true
                    }
                    R.id.action_clear_all -> {
                        showClearAllConfirmationDialog()
                        true
                    }
                    R.id.action_settings -> {
                        findNavController().navigate(R.id.action_chat_to_settings)
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupCategories() {
        // Gộp logic chọn môn học vào 1 chỗ cho gọn
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when (checkedIds.firstOrNull()) {
                binding.chipMath.id -> Category.MATH.displayName
                binding.chipProgramming.id -> Category.PROGRAMMING.displayName
                binding.chipEnglish.id -> Category.ENGLISH.displayName
                else -> Category.MATH.displayName
            }
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewChat.layoutManager = LinearLayoutManager(requireContext())
        chatAdapter = ChatAdapter(emptyList()) { answer ->
            textToSpeech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, null)
        }
        binding.recyclerViewChat.adapter = chatAdapter
    }

    private fun setupQuickSuggestions() {
        val suggestions = listOf(
            getString(R.string.suggestion_math),
            getString(R.string.suggestion_python),
            getString(R.string.suggestion_english)
        )
        for (suggestion in suggestions) {
            val chip = com.google.android.material.chip.Chip(requireContext())
            chip.text = suggestion
            chip.isClickable = true
            chip.setOnClickListener {
                binding.editTextQuestion.setText(suggestion)
                binding.editTextQuestion.setSelection(suggestion.length)
            }
            binding.chipGroupSuggestions.addView(chip)
        }
    }

    private fun setupListeners() {
        binding.buttonSend.setOnClickListener {
            val question = binding.editTextQuestion.text.toString().trim()
            if (question.isNotEmpty()) {
                viewModel.sendQuestion(question, selectedCategory)
                binding.editTextQuestion.text?.clear()
            } else {
                // Đã thay bằng chuỗi R.string
                Toast.makeText(requireContext(), getString(R.string.error_empty_question), Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonVoice.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.prompt_voice_input)) // Chuỗi R.string
            }
            voiceInputLauncher.launch(intent)
        }
    }

//    private fun showMessage(message: String) {
//        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
//    }

    private fun setupObservers() {
        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            chatAdapter.updateMessages(messages)
            if (messages.isNotEmpty()) {
                binding.recyclerViewChat.scrollToPosition(chatAdapter.itemCount - 1)
            }
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
    }

    private fun showClearAllConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_title_clear_history))
            .setMessage(getString(R.string.dialog_message_clear_history))
            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                viewModel.clearHistory()
            }
            .setNegativeButton(getString(R.string.action_cancel), null)
            .show()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.language = Locale("vi", "VN")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        textToSpeech.stop()
        textToSpeech.shutdown()
        _binding = null
    }
}