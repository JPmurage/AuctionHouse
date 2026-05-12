package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import com.loopj.android.http.RequestParams

import cz.msebera.android.httpclient.Header
import cz.msebera.android.httpclient.entity.StringEntity
import org.json.JSONArray
import org.json.JSONObject

class ApiHelper(var context: Context) {
    //POST
    fun post(api: String, params: RequestParams) {
        Toast.makeText(context, "Please wait for response", Toast.LENGTH_LONG).show()
        val client = AsyncHttpClient(true, 80, 443)

        client.post(api, params, object : JsonHttpResponseHandler() {
            override fun onSuccess(
                statusCode: Int,
                headers: Array<out Header>?,
                response: JSONObject?
            ) {
                Toast.makeText(context, "Response: $response", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<out Header>?,
                responseString: String?,
                throwable: Throwable?
            ) {
                if (responseString != null && responseString.startsWith("<!DOCTYPE")) {
                    Toast.makeText(context, "Server Error: Received HTML instead of JSON. Check your URL.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Error: $responseString", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    //Requires Access Token
    fun postLogin(api: String, params: RequestParams) {
        Toast.makeText(context, "Please wait for response", Toast.LENGTH_LONG).show()
        val client = AsyncHttpClient(true, 80, 443)

        client.post(api, params, object : JsonHttpResponseHandler() {
            override fun onSuccess(
                statusCode: Int,
                headers: Array<out Header>?,
                response: JSONObject?
            ) {
                val message = response?.optString("message")
                val user = response?.optJSONObject("user")

                if (user != null) {

                    val username = user.optString("username") ?: ""
                    val email = user.optString("email") ?: ""

                    // 🔐 Save to SharedPreferences
                    val prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    val editor = prefs.edit()
                    editor.putString("USER_NAME", username)
                    editor.putString("USER_EMAIL", email)
                    editor.apply()

                    Toast.makeText(context, "Welcome $username", Toast.LENGTH_LONG).show()

                    // Redirect to Dashboard
                    val intent = Intent(context, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, "$message", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<out Header>?,
                responseString: String?,
                throwable: Throwable?
            ) {
                if (responseString != null && responseString.startsWith("<!DOCTYPE")) {
                    Toast.makeText(context, "Server Error: Received HTML. Check your API URL.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Error: $responseString", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    fun loadProducts(url: String, recyclerView: RecyclerView, progressBar: ProgressBar? = null) {
        progressBar?.visibility = View.VISIBLE
        val layoutManager = GridLayoutManager(context, 2)
        recyclerView.layoutManager = layoutManager
        val client = AsyncHttpClient(true, 80, 443)

        client.get(context, url, null, "application/json", object : JsonHttpResponseHandler() {
            override fun onSuccess(
                statusCode: Int,
                headers: Array<out Header>?,
                response: JSONArray
            ) {
                progressBar?.visibility = View.GONE
                val productList = ProductAdapter.fromJsonArray(response)
                val adapter = ProductAdapter(productList)
                recyclerView.adapter = adapter
            }

            override fun onSuccess(
                statusCode: Int,
                headers: Array<out Header>?,
                response: JSONObject
            ) {
                progressBar?.visibility = View.GONE
                val productsArray = response.optJSONArray("products") ?: response.optJSONArray("data")
                if (productsArray != null) {
                    val productList = ProductAdapter.fromJsonArray(productsArray)
                    val adapter = ProductAdapter(productList)
                    recyclerView.adapter = adapter
                } else {
                    Toast.makeText(context, "No products found in response", Toast.LENGTH_SHORT).show()
                }
            }


            override fun onFailure(
                statusCode: Int,
                headers: Array<out Header>?,
                responseString: String?,
                throwable: Throwable?
            ) {
                progressBar?.visibility = View.GONE
                if (responseString != null && responseString.startsWith("<!DOCTYPE")) {
                    Toast.makeText(context, "Load Failed: Received HTML (Check URL/Endpoint)", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Failed to load products: $responseString", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    //GET
    fun get(api: String, callBack: CallBack) {
        val client = AsyncHttpClient(true, 80, 443)
        //GET to API
        client.get(context, api, null, "application/json",
            object : JsonHttpResponseHandler() {
                //When a JSOn array is Returned
                override fun onSuccess(
                    statusCode: Int,
                    headers: Array<out Header>?,
                    response: JSONArray
                ) {
                    //Push the response to Callback Interface
                    callBack.onSuccess(response)
                }

                override fun onSuccess(
                    statusCode: Int,
                    headers: Array<out Header>?,
                    response: JSONObject?
                ) {
                    //Push the response to Callback Interface
                    callBack.onSuccess(response)
                }

                override fun onFailure(
                    statusCode: Int,
                    headers: Array<out Header>?,
                    responseString: String?,
                    throwable: Throwable?
                ) {
                    callBack.onFailure(responseString)
                }
            })

    }//END GET

    //Interface to used by the GET function above.
    interface CallBack {
        fun onSuccess(result: JSONArray?)
        fun onSuccess(result: JSONObject?)
        fun onFailure(result: String?)
    }

}
