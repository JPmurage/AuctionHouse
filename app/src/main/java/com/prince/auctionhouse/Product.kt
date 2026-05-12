package com.prince.auctionhouse

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import org.json.JSONArray
import java.util.*

data class Product(
    val product_id: Int,
    val product_name: String,
    val product_description: String?,
    val product_cost: Int,
    val product_photo: String?
)

class ProductAdapter(private var productList: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>(), Filterable {

    private var productListFull: List<Product> = ArrayList(productList)

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.product_name)
        val txtDesc: TextView = itemView.findViewById(R.id.product_description)
        val txtPrice: TextView = itemView.findViewById(R.id.product_cost)
        val imgProduct: ImageView = itemView.findViewById(R.id.product_photo)
        val btnPurchase: Button = itemView.findViewById(R.id.purchase)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_sell_item, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.txtName.text = product.product_name
        holder.txtDesc.text = product.product_description ?: "No description"
        holder.txtPrice.text = "Ksh ${product.product_cost}"

        val imageUrl = "https://jpmurage.alwaysdata.net/static/images/${product.product_photo}"

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.imgProduct)

        holder.btnPurchase.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, BidActivity::class.java).apply {
                putExtra("PRODUCT_ID", product.product_id)
                putExtra("PRODUCT_NAME", product.product_name)
                putExtra("PRODUCT_COST", product.product_cost)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = productList.size

    // SEARCH LOGIC: This filters the list based on user input
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filteredList = mutableListOf<Product>()
                if (constraint == null || constraint.isEmpty()) {
                    filteredList.addAll(productListFull)
                } else {
                    val filterPattern = constraint.toString().lowercase(Locale.ROOT).trim()
                    for (item in productListFull) {
                        if (item.product_name.lowercase(Locale.ROOT).contains(filterPattern) ||
                            (item.product_description?.lowercase(Locale.ROOT)?.contains(filterPattern) == true)) {
                            filteredList.add(item)
                        }
                    }
                }
                val results = FilterResults()
                results.values = filteredList
                return results
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                productList = results?.values as List<Product>
                notifyDataSetChanged()
            }
        }
    }

    companion object {
        fun fromJsonArray(jsonArray: JSONArray): List<Product> {
            val list = mutableListOf<Product>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(Product(
                    obj.getInt("product_id"),
                    obj.getString("product_name"),
                    obj.optString("product_description", ""),
                    obj.getInt("product_cost"),
                    obj.optString("product_photo", "")
                ))
            }
            return list
        }
    }
}
