package com.example.news.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.news.databinding.FragmentProfileBinding
import com.example.news.util.BookmarkManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val savedCount = BookmarkManager.getAll(requireContext()).size
        binding.tvSavedCount.text = "$savedCount artikel tersimpan"

        binding.btnClearSaved.setOnClickListener {
            BookmarkManager.clearAll(requireContext())
            binding.tvSavedCount.text = "0 artikel tersimpan"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}