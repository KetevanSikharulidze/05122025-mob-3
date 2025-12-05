package com.example.a05122025_mob_3

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a05122025_mob_3.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    private val dbRef = FirebaseDatabase.getInstance().getReference("companies")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        upload()
        rvInit()
    }

    private fun rvInit() = with(binding) {

        val adapter = RecyclerViewAdapter()
        rv.adapter = adapter
        rv.layoutManager = LinearLayoutManager(this@MainActivity)

        loadData {
            adapter.submitList(it)
        }
    }

    private fun loadData(onComplete : (List<Company>) -> Unit){
//        dbRef.addListenerForSingleValueEvent()
        dbRef.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {

                val companies = mutableListOf<Company>()
                for (companySnapshot in snapshot.children) {
                    val company = companySnapshot.getValue(Company::class.java)
                    if (company != null){
                        companies.add(company)
                    }
                }
                onComplete(companies)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun upload() = with(binding) {

        updateBtn.setOnClickListener {
            val name = companyNameET.text.toString()
            val foundedYear = companyFoundedYearET.text.toString()
            val email = companyEmailET.text.toString()
            val url = companyAvatarUrlET.text.toString()

            if (foundedYear.isEmpty()) {
                Toast.makeText(this@MainActivity, "founded year is empty", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            val year = foundedYear.toInt()

            val company = Company(name, year, url, email)

            dbRef.child(name).setValue(company).addOnCompleteListener {
                if (it.isSuccessful) {
                    companyNameET.text.clear()
                    companyEmailET.text.clear()
                    companyAvatarUrlET.text.clear()
                    companyFoundedYearET.text.clear()
                } else {
                    Toast.makeText(this@MainActivity, it.exception?.message, Toast.LENGTH_SHORT)
                        .show()
                }
            }.addOnFailureListener {
                Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_SHORT).show()
            }

        }


    }
}