package com.example.peoplelistk
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private val people = mutableListOf<String>()

    private lateinit var adapter: ArrayAdapter<String>

    private lateinit var editName: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editName = findViewById(R.id.editName)
        val lvPeople = findViewById<ListView>(R.id.people)

        generatePeople(15)

        adapter = ArrayAdapter(
            this,
            R.layout.item,
            R.id.textPerson,
            people
        )
        lvPeople.adapter = adapter
    }

    private fun generatePeople(count: Int) {
        val firstNames = resources.getStringArray(R.array.first_names)
        val lastNames = resources.getStringArray(R.array.last_names)

        people.clear()
        repeat(count) {
            val first = firstNames.random()
            val last = lastNames.random()
            people.add("$first $last")
        }
    }

    fun onAddPersonClick(view: View) {
        val name = editName.text.toString().trim()

        if (name.isEmpty()) {
            val firstNames = resources.getStringArray(R.array.first_names)
            val lastNames = resources.getStringArray(R.array.last_names)
            val randomPerson = "${firstNames.random()} ${lastNames.random()}"
            people.add(randomPerson)
            Toast.makeText(this, "Добавлен: $randomPerson", Toast.LENGTH_SHORT).show()
        } else {
            people.add(name)
            editName.text.clear()
            Toast.makeText(this, "Добавлен: $name", Toast.LENGTH_SHORT).show()
        }

        adapter.notifyDataSetChanged()
    }
}