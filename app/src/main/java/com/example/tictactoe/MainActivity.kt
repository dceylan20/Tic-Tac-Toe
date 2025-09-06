package com.example.tictactoe

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var boardGrid: GridLayout
    private lateinit var turnTextView: TextView
    private lateinit var playerXScore: TextView
    private lateinit var playerOScore: TextView
    private lateinit var drawScore: TextView
    private lateinit var playAgainButton: Button

    private lateinit var board: Array<Array<Button>>
    private var currentPlayer = "X"
    private var xWins = 0
    private var oWins = 0
    private var draws = 0
    private var gameEnded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        boardGrid = findViewById(R.id.boardGrid)
        turnTextView = findViewById(R.id.turnTextView)
        playerXScore = findViewById(R.id.playerXScore)
        playerOScore = findViewById(R.id.playerOScore)
        drawScore = findViewById(R.id.drawScore)
        playAgainButton = findViewById(R.id.playAgainButton)

        initBoard()
        playAgainButton.setOnClickListener {
            resetBoard()
        }
    }

    private fun initBoard() {
        val buttonSize = (resources.displayMetrics.widthPixels * 0.28).toInt()

        board = Array(3) { row ->
            Array(3) { col ->
                val button = Button(this)
                button.textSize = 32f
                button.layoutParams = ViewGroup.LayoutParams(buttonSize, buttonSize)
                button.setOnClickListener { onCellClicked(row, col) }
                button.background = ContextCompat.getDrawable(this, R.drawable.grid_cell)
                boardGrid.addView(button)
                button
            }
        }
    }


    private fun onCellClicked(row: Int, col: Int) {
        val button = board[row][col]
        if (button.text.isNotEmpty() || gameEnded) return

        button.text = currentPlayer
        if (checkWin()) {
            gameEnded = true
            playAgainButton.isEnabled = true
            if (currentPlayer == "X") {
                xWins++
                playerXScore.text = "X Wins: $xWins"
            } else {
                oWins++
                playerOScore.text = "O Wins: $oWins"
            }
            turnTextView.text = "Player $currentPlayer wins!"
        } else if (isDraw()) {
            gameEnded = true
            playAgainButton.isEnabled = true
            draws++
            drawScore.text = "Draws: $draws"
            turnTextView.text = "It's a draw!"
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            turnTextView.text = "Player $currentPlayer's Turn"
        }
    }

    private fun isDraw(): Boolean {
        return board.flatten().all { it.text.isNotEmpty() }
    }

    private fun checkWin(): Boolean {
        val lines = listOf(
            // Rows
            listOf(board[0][0], board[0][1], board[0][2]),
            listOf(board[1][0], board[1][1], board[1][2]),
            listOf(board[2][0], board[2][1], board[2][2]),
            // Columns
            listOf(board[0][0], board[1][0], board[2][0]),
            listOf(board[0][1], board[1][1], board[2][1]),
            listOf(board[0][2], board[1][2], board[2][2]),
            // Diagonals
            listOf(board[0][0], board[1][1], board[2][2]),
            listOf(board[0][2], board[1][1], board[2][0])
        )

        for (line in lines) {
            if (line.all { it.text == currentPlayer }) {
                line.forEach { it.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark)) }
                return true
            }
        }

        return false
    }

    private fun resetBoard() {
        for (row in board) {
            for (button in row) {
                button.text = ""
                button.setTextColor(ContextCompat.getColor(this, android.R.color.black))
            }
        }
        currentPlayer = "X"
        gameEnded = false
        turnTextView.text = "Player X's Turn"
        playAgainButton.isEnabled = false
    }
}
