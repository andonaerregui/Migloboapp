package com.example.migloboapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.migloboapp.databinding.FragmentFirstBinding

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Acá modificás los dos textos que sí existen en tu XML:
        binding.txtContenidoEvento.text = "¡El evento empezó con éxito!"
        binding.txtDetallesOcultos.text = "Estos son los detalles que estaban ocultos."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}