package com.example.cryptowatch

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupSpinners()
        setupRecyclerView()
        observeViewModel()
        initView()
    }

    private fun setupSpinners() {
        val cryptoSpinner = findViewById<Spinner>(R.id.spinner_crypto)
        val fiatSpinner = findViewById<Spinner>(R.id.spinner_fiat)

        val cryptos = arrayOf("BTC", "ETH", "SOL", "DOGE", "XRP")
        val cryptoAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cryptos)
        cryptoSpinner.adapter = cryptoAdapter

        val fiats = arrayOf("USD", "EUR", "RUB", "GBP", "CNY")
        val fiatAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fiats)
        fiatSpinner.adapter = fiatAdapter
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_history)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = HistoryAdapter()
        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.currentPrice.observe(this) { price ->
            findViewById<TextView>(R.id.text_counter).text = price ?: "—"
        }

        viewModel.priceHistory.observe(this) { history ->
            adapter.submitList(history.toList())
        }
    }

    private fun initView() {
        findViewById<Button>(R.id.btn_increment).setOnClickListener {
            val crypto = findViewById<Spinner>(R.id.spinner_crypto).selectedItem.toString()
            val fiat = findViewById<Spinner>(R.id.spinner_fiat).selectedItem.toString()
            viewModel.fetchAndSavePrice(crypto, fiat)
        }
    }
}

class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {
    private var items: List<String> = emptyList()

    fun submitList(newItems: List<String>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val textView = TextView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 16, 16, 16)
            textSize = 18f
        }
        return ViewHolder(textView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = items[position]
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)
}