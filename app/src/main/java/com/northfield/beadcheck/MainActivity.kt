package com.northfield.beadcheck

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.northfield.beadcheck.ui.BeadCheckAppRoot
import com.northfield.beadcheck.ui.BeadCheckViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: BeadCheckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            viewModel.handleLaunchIntentAction(intent?.action)
        }
        setContent {
            BeadCheckAppRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchIntentAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeRefresh()
    }
}
