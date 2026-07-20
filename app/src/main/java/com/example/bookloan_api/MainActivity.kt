package com.example.bookloan_api
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.kittinunf.fuel.core.extensions.jsonBody
import com.github.kittinunf.fuel.httpDelete
import com.github.kittinunf.fuel.httpGet
import com.github.kittinunf.fuel.httpPost
import com.github.kittinunf.result.Result
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    //'executor' creates a background thread to handle our API calls so the app doesn't freeze.
    private val executor = Executors.newSingleThreadExecutor()
    // 'handler' acts as a bridge back to the Main thread.
    // it uses this handler to update the UI (like TextViews), because ONLY the Main thread can touch the UI.
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var outputTextView: TextView
    private lateinit var inputIdEditText: EditText

    // Define your Droplet IP and Port here as a constant
    // The base URL of your REST API. It points to a specific IP and port on a DigitalOcean droplet.
    private val BASE_URL = "http://192.241.156.9:8080/loans"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        outputTextView = findViewById(R.id.txtOutput)
        inputIdEditText = findViewById(R.id.etInputId)

        findViewById<Button>(R.id.btnGetAll).setOnClickListener {
            hideKeyboard() //This hides the keyboard so the user can see the results, you still will be able to type on your computer tho
            getAllLoans()
        }

        findViewById<Button>(R.id.btnGetById).setOnClickListener {
            hideKeyboard()
            val idText = inputIdEditText.text.toString()
            if (idText.isNotEmpty()) {
                try {
                    //Converts to an Int
                    val id = idText.toInt()
                    getLoanById(id)
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Please enter a valid numeric Loan ID.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please enter a Loan ID.", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnGetByMember).setOnClickListener {
            hideKeyboard()
            val memberId = inputIdEditText.text.toString()
            if (memberId.isNotEmpty()) {
                getLoansByMemberId(memberId)
            } else {
                Toast.makeText(this, "Please enter a Member ID.", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnCreate).setOnClickListener {
            hideKeyboard()
            createNewLoan()
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            hideKeyboard()
            val idText = inputIdEditText.text.toString()
            if (idText.isNotEmpty()) {
                try {
                    val id = idText.toInt()
                    deleteLoanById(id)
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Please enter a valid numeric Loan ID.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please enter a Loan ID.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    //Actual API calls
    private fun getAllLoans() {
        val url = "$BASE_URL/" // Matches the endpoint: GET /loans/
        outputTextView.text = "Fetching all loans..."

        //Move to background thread
        executor.execute {
            //Use Fuel to make an HTTP GET request
            // (_, _, result) The underscores mean: "I dont need this" but it the functions are
            //request, response, result (Google to increase your knowledge)

            url.httpGet().responseString { _, _, result ->
                handler.post {
                    when (result) {
                        is Result.Success -> {
                            val json = result.get() // Extract the raw JSON string
                            try {
                                // Use Gson to convert the JSON string into a Kotlin List of 'Loan' objects
                                val loans = Gson().fromJson(json, Array<Loan>::class.java).toList()
                                if (loans.isNotEmpty()) {
                                    val formattedOutput = loans.joinToString(separator = "\n\n") { loan ->
                                        "Loan ID: ${loan.loanID}\nAmount: ${loan.amount}\nMember ID: ${loan.memberID}\nMessage: ${loan.message}"
                                    }
                                    outputTextView.text = formattedOutput
                                } else {
                                    outputTextView.text = "No loans found."
                                }
                            } catch (e: JsonSyntaxException) {
                                // The server responded, but the JSON didn't match our 'Loan' data class
                                Log.e("GetAllLoans", "JSON parsing error: ${e.message}")
                                outputTextView.text = "Error: Could not parse server response."
                            }
                        }
                        is Result.Failure -> {
                            val ex = result.getException()
                            Log.e("GetAllLoans", "API Error: ${ex.message}")
                            outputTextView.text = "Error: Could not fetch loans from the server."
                        }
                    }
                }
            }
        }
    }
}

private fun getLoanById(id: Int) {

}

private fun getLoansByMemberId(memberid: String) {

}

private fun createNewLoan() {

}

private fun deleteLoanById(id: Int) {

}

// a small helper function that forces the on-screen keyboard to close
// We call this right after a button is pressed so the keyboard doesn't hide the result text
private fun hideKeyboard() {

}