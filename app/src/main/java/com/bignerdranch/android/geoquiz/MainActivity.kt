package com.bignerdranch.android.geoquiz

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bignerdranch.android.geoquiz.databinding.ActivityMainBinding

private const val TAG = "MainActivity"
//private const val KEY_INDEX = "index"

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val quizViewModel: QuizViewModel by lazy {
        ViewModelProvider(this).get(QuizViewModel::class.java)
    }
    private val cheatLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "result code is = " + result.resultCode.toString())
        if (result.resultCode == Activity.RESULT_OK || result.resultCode == Activity.RESULT_CANCELED ) {
            Log.d(TAG, "before call quizmodel.isCheater is = " + quizViewModel.isCheater.toString())
            quizViewModel.isCheater = result.data?.getBooleanExtra(EXTRA_ANSWER_SHOWN, false) ?: false
            Log.d(TAG, "after call quizmodel.isCheater is = " + quizViewModel.isCheater.toString())
            Log.d(TAG, "intent returned to main = $" + result.data?.getBooleanExtra(
                EXTRA_ANSWER_SHOWN, true))
        }
    }
    // private lateinit var trueButton: Button
    // use lateinit on property declarations to notify complier
    // that you will provide a non-null view value before attempting
    // to use the contents of the property
    //private lateinit var falseButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        setContentView(R.layout.activity_main) // This is the resource ID
//        val currentIndex = savedInstanceState?.getInt(KEY_INDEX, 0) ?: 0

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        trueButton = findViewById(R.id.true_button)
//        falseButton = findViewById(R.id.false_button)
//        trueButton.setOnClickListener { view: View ->
        binding.trueButton.setOnClickListener {
            checkAnswer(true)
        }

//        falseButton.setOnClickListener { view : View ->
        binding.falseButton.setOnClickListener {
            checkAnswer(false)
        }

        binding.nextButton.setOnClickListener {
            quizViewModel.moveToNext()
            updateQuestion()
        }

        binding.cheatButton.setOnClickListener {
            val answerIsTrue = quizViewModel.currentQuestionAnswer
            val isCheater = quizViewModel.isCheater
            val intent = CheatActivity.newIntent(this@MainActivity, answerIsTrue, isCheater) ///
            cheatLauncher.launch(intent)
        }

        binding.prevButton.setOnClickListener {
            quizViewModel.moveToPrev()
            updateQuestion()
        }
        updateQuestion()
    }

    private fun updateQuestion() {
        val questionTextResId = quizViewModel.currentQuestionText
        binding.questionTextView.setText(questionTextResId)
    }

    private fun checkAnswer(userAnswer: Boolean) {
        val correctAnswer =  quizViewModel.currentQuestionAnswer

//        val messageResId = if (userAnswer == correctAnswer) {
//            R.string.correct_toast
//        } else {
//            R.string.incorrect_toast
//        }
        val messageResId = when {
            quizViewModel.isCheater -> R.string.judgement_toast
            userAnswer == correctAnswer -> R.string.correct_toast
            else -> R.string.incorrect_toast
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT)
            .show()
    }
}