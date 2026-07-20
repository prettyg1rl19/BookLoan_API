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
                    Toast.makeText(
                        this,
                        "Please enter a valid numeric Loan ID.",
                        Toast.LENGTH_SHORT
                    ).show()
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
                    Toast.makeText(
                        this,
                        "Please enter a valid numeric Loan ID.",
                        Toast.LENGTH_SHORT
                    ).show()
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
                                    val formattedOutput =
                                        loans.joinToString(separator = "\n\n") { loan ->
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


    private fun getLoanById(id: Int) {
        val url = "BASE_URL/$id"
        outputTextView.text = "Fetching  loan with ID"

        executor.execute {
            url.httpGet().responseString { _, response, result ->
                handler.post {
                    //Http Status 404 means "Not Found". we check this before trying to parse the data
                    if(response.statusCode == 404)
                    {
                        outputTextView.text = "Loan with ID $id not found."
                        return@post //Exit the handler block early
                    }
                    when(result) {
                        is Result.Success -> {
                            try {
                                //Parse a single loan
                                val loan = Gson().fromJson(result.get(), Loan::class.java)
                                val formattedOutput = "Loan ID: ${loan.loanID}\nAmount: " +
                                        "${loan.amount}\nMember ID: ${loan.memberID}\nMessage: " +
                                        "${loan.message}"
                                outputTextView.text = formattedOutput
                            } catch(e: JsonSyntaxException) {
                                Log.e("GetLoanById", "JSON parsing error: ${e.message}")
                                outputTextView.text = "Error: Cold not parse server response"
                            }
                        }
                        is Result.Failure -> {
                            val ex = result.getException()
                            Log.e("getLoanById", "API Error: ${ex.message}")
                            outputTextView.text = "Error: Could not fetch loan"
                        }
                    }
                }
            }
        }
    }

    private fun getLoansByMemberId(memberId: String)
    {
        val url = "BASE_URL/$memberId"
        outputTextView.text = "Fetching loan for member: $memberId..."

        executor.execute {
            url.httpGet().responseString { _, response, result ->
                handler.post {
                    when (result) {
                        is Result.Success -> {
                            try {
                                //A member  can have multiple loans, so we can expect an array of loans nacl
                                val loans =
                                    Gson().fromJson(result.get(), Array<Loan>::class.java).toList()
                                if (loans.isNotEmpty()) {
                                    val formattedOutput =
                                        loans.joinToString(separator = "\n\n") { loan ->
                                            "Loan ID: ${loan.loanID}\nAmount: " +
                                                    "${loan.amount}\nMember ID: ${loan.memberID}\nMessage: " +
                                                    "${loan.message}"
                                        }
                                    outputTextView.text = formattedOutput
                                } else {
                                    outputTextView.text = "No loans found for memebr $memberId"
                                }
                            } catch (e: JsonSyntaxException) {
                                Log.e("GetLoansByMemberId", "JSON parsing error: ${e.message}")
                                outputTextView.text = "Error: Cold not parse server response"
                            }
                        }
                        is Result.Failure -> {
                            val ex = result.getException()
                            Log.e("GetLoansByMemberId", "API Error: ${ex.message}")
                            outputTextView.text = "Error: Could not fetch loans"
                        }
                    }
                }
            }
        }
    }

    private fun createNewLoan()
    {
        val url = "BASE_URL/"
        outputTextView.text = "Creating a new loan"

        executor.execute {
            //Create a dummy loan object to e-send to the server
            val newLoan = LoanPost("15.99", "M6001", "Added by Android Studio")
            //Convert the kotlin object into a JSON string so the server can understand it
            val jsonBody = Gson().toJson(newLoan)

            //use .HttpPost
            url.httpPost()
                .jsonBody(jsonBody)
                .responseString { _, response, result ->
                    handler.post {
                        when (result) {
                            is Result.Success -> {
                                //HTTP Status 201 means "Created successfully"
                                if (response.statusCode == 201) {
                                    try {
                                        //the server send back the created loan
                                        val createdLoan =
                                            Gson().fromJson(result.get(), Loan::class.java)
                                        outputTextView.text =
                                            "Successfully created loan:\n\nLoand ID: " +
                                                    "${createdLoan.loanID}\nAmount: ${createdLoan.amount}}"
                                    } catch (e: JsonSyntaxException) {
                                        Log.e("CreatedNewLoan", "JSON parsing error: ${e.message}")
                                        outputTextView.text =
                                            "Error: Cold not parse server response"
                                    }
                                } else {
                                    outputTextView.text =
                                        "Failed to create loan. Status: ${response.statusCode}"
                                }
                            }is Result.Failure -> {
                                val ex = result.getException()
                                Log.e("CreateNewLoan", "API Error: ${ex.message}")
                                outputTextView.text = "Error: Could not create loan"
                            }
                        }
                    }
                }
        }
    }

    private fun deleteLoanById(id: Int) {
        val url = "BASE_URL/$id"
        outputTextView.text = "Deleting loan with ID: $id..."

        executor.execute {
            url.httpGet().responseString { _, response, _ ->
                handler.post {
                    when (response.statusCode) {
                        204 -> { //HTTP 204 means "No Content" (Deletion was successful)
                            outputTextView.text = "Successfully deleted loan with ID: $id"
                        }

                        404 -> { //HTTP 404 means "Not Found" (Nothing to delete)
                            outputTextView.text = "Loan with ID: $id not found"
                        }

                        else -> { //Any other code is treated as an error
                            Log.e("DeleteLoanById", "API Error: Status Code ${response.statusCode}")
                            outputTextView.text = "Error: Could not delete loan. Status: ${response.statusCode}"
                        }
                    }
                }
            }
        }
    }

    // a small helper function that forces the on-screen keyboard to close
    // We call this right after a button is pressed so the keyboard doesn't hide the result text
    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(inputIdEditText.windowToken, 0)
    }
}