package com.example.spotifies.presentation.search

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.credentials.*
import androidx.credentials.exceptions.ClearCredentialException
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.spotifies.data.local.dao.SearchDao
import com.example.spotifies.data.local.entity.searchData.SearchEntity
import com.example.spotifies.roomdb.MyApplication
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.pro.spotifies.R
import kotlinx.coroutines.launch

class UpdateFragment : Fragment() {

    private val TAG = "UpdateFragment"
    private lateinit var auth: FirebaseAuth


    private var id: Int = -1
    private var searchText: String? = null
    private lateinit var editText: EditText
    private lateinit var updateButton: Button
    private lateinit var searchHistoryDao: SearchDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        searchHistoryDao = MyApplication.db.searchDao()

        arguments?.let {
            id = it.getInt(ARG_ID, -1)
            searchText = it.getString(ARG_SEARCH_TEXT)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.card_update, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        editText = view.findViewById(R.id.input_text)
        updateButton = view.findViewById(R.id.update_button)

        editText.hint = searchText ?: ""

        updateButton.setOnClickListener {
            val input = editText.text.toString().trim()
            if (input.isNotEmpty()) {
                val updatedEntity = SearchEntity(id, input)
                searchHistoryDao.UpdateByPk(updatedEntity)
                Toast.makeText(requireContext(), "Updated", Toast.LENGTH_SHORT).show()
                Log.d(TAG, "Updated search text to: $input")
            } else {
                Toast.makeText(requireContext(), "Enter valid input", Toast.LENGTH_SHORT).show()
            }
        }




    }



    companion object {
        private const val ARG_ID = "arg_id"
        private const val ARG_SEARCH_TEXT = "arg_search_text"

        fun newInstance(id: Int, searchText: String): UpdateFragment {
            return UpdateFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, id)
                    putString(ARG_SEARCH_TEXT, searchText)
                }
            }
        }
    }
}
