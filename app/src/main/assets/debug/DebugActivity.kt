package <?package_name?>

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView

class DebugActivity : Activity() {

    private val exceptionMap = mapOf(
        "StringIndexOutOfBoundsException" to "Invalid string operation\n",
        "IndexOutOfBoundsException" to "Invalid list operation\n",
        "ArithmeticException" to "Invalid arithmetical operation\n",
        "NumberFormatException" to "Invalid toNumber block operation\n",
        "ActivityNotFoundException" to "Invalid intent operation\n"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val formattedMessage = SpannableStringBuilder()
        val intent = intent
        val errorMessage = intent?.getStringExtra("error") ?: ""

        if (errorMessage.isNotEmpty()) {
            val split = errorMessage.split("\n")

            val exceptionType = split[0]
            val message = exceptionMap[exceptionType] ?: ""

            if (message.isNotEmpty()) {
                formattedMessage.append(message)
            }

            for (i in 1 until split.size) {
                formattedMessage.append(split[i])
                formattedMessage.append("\n")
            }
        } else {
            formattedMessage.append("No error message available.")
        }

        setTitle((title ?: "").toString() + " Crashed")

        val errorView = TextView(this)
        errorView.text = formattedMessage
        errorView.setTextIsSelectable(true)

        val hscroll = HorizontalScrollView(this)
        val vscroll = ScrollView(this)

        hscroll.addView(vscroll)
        vscroll.addView(errorView)

        setContentView(hscroll)
    }
}
