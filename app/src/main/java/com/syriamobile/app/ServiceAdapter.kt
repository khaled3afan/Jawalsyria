package com.syriamobile.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

sealed class Row {
    data class Header(val company: String, val categoryName: String) : Row()
    data class Item(val item: ServiceItem) : Row()
}

class ServiceAdapter(
    private val onItemClick: (ServiceItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }

    private var rows: List<Row> = emptyList()

    fun submit(categories: List<ServiceCategory>) {
        val newRows = mutableListOf<Row>()
        for (category in categories) {
            if (category.items.isEmpty()) continue
            newRows.add(Row.Header(category.company, category.categoryName))
            category.items.forEach { newRows.add(Row.Item(it)) }
        }
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        when (rows[position]) {
            is Row.Header -> TYPE_HEADER
            is Row.Item -> TYPE_ITEM
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(inflater.inflate(R.layout.item_header, parent, false))
        } else {
            ItemViewHolder(inflater.inflate(R.layout.item_service, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderViewHolder).bind(row)
            is Row.Item -> (holder as ItemViewHolder).bind(row.item, onItemClick)
        }
    }

    override fun getItemCount(): Int = rows.size

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title = itemView.findViewById<android.widget.TextView>(R.id.headerTitle)
        private val dot = itemView.findViewById<View>(R.id.colorDot)

        fun bind(header: Row.Header) {
            title.text = "${header.company} • ${header.categoryName}"
            val color = when (header.company) {
                "سيريتل" -> R.color.syriatel_color
                "MTN" -> R.color.mtn_color
                else -> R.color.brand_primary
            }
            dot.setBackgroundResource(color)
        }
    }

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title = itemView.findViewById<android.widget.TextView>(R.id.itemTitle)
        private val subtitle = itemView.findViewById<android.widget.TextView>(R.id.itemSubtitle)
        private val code = itemView.findViewById<android.widget.TextView>(R.id.itemCode)
        private val button = itemView.findViewById<com.google.android.material.button.MaterialButton>(R.id.actionButton)

        fun bind(item: ServiceItem, onItemClick: (ServiceItem) -> Unit) {
            title.text = item.title
            subtitle.text = item.subtitle
            code.text = item.displayCode
            button.text = if (item.type == ActionType.USSD) "اتصال" else "إرسال"
            val click = View.OnClickListener { onItemClick(item) }
            button.setOnClickListener(click)
            itemView.setOnClickListener(click)
        }
    }
}
