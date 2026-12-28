package com.salman.javakod;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private TextView display;
    private String currentInput = "";
    private String firstOperand = "";
    private String operator = "";
    private boolean shouldResetDisplay = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);

        setupButtons();
    }

    private void setupButtons() {
        int[] buttonIds = {
                R.id.button_0, R.id.button_1, R.id.button_2, R.id.button_3,
                R.id.button_4, R.id.button_5, R.id.button_6, R.id.button_7,
                R.id.button_8, R.id.button_9, R.id.button_div, R.id.button_mul,
                R.id.button_sub, R.id.button_add, R.id.button_clear, R.id.button_eq
        };

        for (int id : buttonIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handleButtonClick(v);
                }
            });
        }
    }

    private void handleButtonClick(View v) {
        int id = v.getId();

        if (id == R.id.button_clear) {
            clearAll();
        } else if (id == R.id.button_eq) {
            calculate();
        } else if (id == R.id.button_add || id == R.id.button_sub ||
                id == R.id.button_mul || id == R.id.button_div) {
            setOperator(((Button) v).getText().toString());
        } else {
            appendNumber(((Button) v).getText().toString());
        }
    }

    private void appendNumber(String number) {
        if (currentInput.equals("0") && !operator.isEmpty()) {
            currentInput = number;
        } else {
            currentInput += number;
        }

        if (shouldResetDisplay) {
            currentInput = number;
            shouldResetDisplay = false;
        }
        updateDisplay();
    }

    private void setOperator(String op) {
        if (!firstOperand.isEmpty() && !operator.isEmpty() && !shouldResetDisplay) {
            calculate();
        }
        firstOperand = currentInput;
        operator = op;
        shouldResetDisplay = false;
    }

    private void calculate() {
        if (firstOperand.isEmpty() || currentInput.isEmpty() || operator.isEmpty()) {
            return;
        }

        double num1 = Double.parseDouble(firstOperand);
        double num2 = Double.parseDouble(currentInput);
        double result = 0;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "*":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0) {
                    display.setText("خطا");
                    clearAll();
                    shouldResetDisplay = true;
                    return;
                }
                result = num1 / num2;
                break;
        }

        // Format to remove trailing zeros if not a decimal
        String resultStr = String.valueOf(result);
        if (resultStr.endsWith(".0")) {
            resultStr = resultStr.substring(0, resultStr.length() - 2);
        }
        currentInput = resultStr;
        operator = "";
        firstOperand = "";
        display.setText(currentInput);
        shouldResetDisplay = true;
    }

    private void clearAll() {
        currentInput = "";
        firstOperand = "";
        operator = "";
        updateDisplay();
    }

    private void updateDisplay() {
        display.setText(currentInput);
    }
}