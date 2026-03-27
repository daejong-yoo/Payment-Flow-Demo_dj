package com.djyoo.payment_flow.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.djyoo.payment_flow.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
