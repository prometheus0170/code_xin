package com.example.dack.ui.history

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dack.R
import com.example.dack.adapter.HistoryAdapter
import com.example.dack.databinding.FragmentHistoryBinding
import com.example.dack.model.ChatMessage
import com.example.dack.repository.Repository
import com.example.dack.viewmodel.HistoryViewModel
import com.example.dack.viewmodel.HistoryViewModelFactory
import com.google.android.material.snackbar.Snackbar


class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: HistoryAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as AppCompatActivity).supportActionBar?.title = "Lịch sử học tập"
        (activity as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setHasOptionsMenu(true)

        val repository = Repository(requireContext())
        viewModel = ViewModelProvider(this, HistoryViewModelFactory(repository)).get(HistoryViewModel::class.java)

        binding.recyclerViewHistory.layoutManager = LinearLayoutManager(requireContext())
        adapter = HistoryAdapter(emptyList())
        binding.recyclerViewHistory.adapter = adapter

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.updateMessages(messages)
            if (messages.isEmpty()) {
                Toast.makeText(requireContext(), "Không có lịch sử", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.deleteSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Đã xóa", Toast.LENGTH_SHORT).show()
            }
        }

        setupSwipeToDelete()
        viewModel.loadMessages()
    }

    private fun setupSwipeToDelete() {
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false   // Không hỗ trợ kéo thả
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition  // dùng bindingAdapterPosition thay vì adapterPosition (đã deprecated)
                if (position != RecyclerView.NO_POSITION) {
                    val message = adapter.getCurrentList()[position]
                    showDeleteConfirmationDialog(message, position)
                }
            }

            // Thêm tuỳ chọn vẽ nền đỏ khi vuốt
            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val background = ColorDrawable(ContextCompat.getColor(requireContext(), R.color.red_delete))
                background.setBounds(
                    viewHolder.itemView.left,
                    viewHolder.itemView.top,
                    viewHolder.itemView.right,
                    viewHolder.itemView.bottom
                )
                background.draw(c)
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
    }

    private fun showDeleteConfirmationDialog(message: ChatMessage, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa câu hỏi")
            .setMessage("Bạn có chắc muốn xóa: \"${message.question.take(50)}...\"?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteMessage(message)
            }
            .setNegativeButton("Hủy") { _, _ ->
                adapter.notifyItemChanged(position)
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_main, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_clear_all -> {
                showClearAllConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showClearAllConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa toàn bộ lịch sử")
            .setMessage("Bạn có chắc muốn xóa tất cả?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.clearAllHistory()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}