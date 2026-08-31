package com.example.firebasechatapp

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private lateinit var layoutContainer: LinearLayout
    private lateinit var etMessage: EditText
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Realtime Database "messages" reference
        dbRef = FirebaseDatabase.getInstance().getReference("messages")

        layoutContainer = findViewById(R.id.layout_chat_container)
        etMessage = findViewById(R.id.et_message)
        scrollView = findViewById(R.id.scroll_view)
        
        val tvUserEmail = findViewById<TextView>(R.id.tv_user_email)
        val btnLogout = findViewById<Button>(R.id.btn_logout)
        val btnSend = findViewById<ImageButton>(R.id.btn_send)

        tvUserEmail.text = "User: ${currentUser.email}"

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnSend.setOnClickListener {
            val msgText = etMessage.text.toString().trim()
            if (msgText.isNotEmpty()) {
                val email = currentUser.email ?: "Anonymous"
                val map = mapOf(
                    "sender" to email,
                    "text" to msgText,
                    "timestamp" to System.currentTimeMillis()
                )
                dbRef.push().setValue(map)
                etMessage.text.clear()
            }
        }

        // Live listening to message changes
        dbRef.orderByChild("timestamp").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                layoutContainer.removeAllViews()
                
                for (child in snapshot.children) {
                    val sender = child.child("sender").getValue(String::class.java) ?: ""
                    val text = child.child("text").getValue(String::class.java) ?: ""
                    
                    addMessageBubble(sender, text, sender == currentUser.email)
                }
                
                // Auto scroll to bottom
                scrollView.post {
                    scrollView.fullScroll(ScrollView.FOCUS_DOWN)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ChatActivity, "Database Error: " + error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun addMessageBubble(sender: String, message: String, isMine: Boolean) {
        val bubble = TextView(this).apply {
            text = "$sender:\n$message"
            setPadding(24, 16, 24, 16)
            textSize = 14f
            
            // Set margins
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 8, 16, 8)
                gravity = if (isMine) Gravity.END else Gravity.START
            }
            layoutParams = params

            if (isMine) {
                setBackgroundResource(android.R.drawable.editbox_dropdown_light_frame)
                setTextColor(resources.getColor(R.color.white, theme))
                backgroundTintList = resources.getColorStateList(R.color.primary, theme)
            } else {
                setBackgroundResource(android.R.drawable.editbox_dropdown_light_frame)
                setTextColor(resources.getColor(R.color.text_main, theme))
                backgroundTintList = resources.getColorStateList(R.color.card_bg, theme)
            }
        }

        layoutContainer.addView(bubble)
    }
}
