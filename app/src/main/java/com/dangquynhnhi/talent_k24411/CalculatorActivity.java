package com.dangquynhnhi.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

public class CalculatorActivity extends AppCompatActivity {

    private static final int MAX_INPUT_DIGITS = 15;

    TextView txtExpression;
    TextView txtFormula;
    TextView txtMemoryBadge;

    TextView txtMC, txtMR, txtMPlus, txtMMinus, txtMS, txtM;
    ImageButton btnBackCalc;
    Button btnPercent, btnCE, btnDivision, btnSquare, btnSqrt, btnToggleSign;

    private String currentInput = "0";
    private double firstOperand = 0.0;
    private String pendingOperator = null;
    private boolean waitingForSecondOperand = false;
    private boolean justEvaluated = false;
    private boolean hasError = false;

    private String lastOperator = null;
    private double lastSecondOperand = 0.0;

    private double memoryValue = 0.0;
    private boolean hasMemory = false;
    private final List<Double> memoryHistory = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
        updateMemoryUI();
        updateDisplay();
    }

    private void addViews() {
        txtExpression = findViewById(R.id.txtExpression);
        txtFormula = findViewById(R.id.txtFormula);
        txtMemoryBadge = findViewById(R.id.txtMemoryBadge);

        btnBackCalc = findViewById(R.id.btnBackCalc);

        txtMC = findViewById(R.id.txtMC);
        txtMR = findViewById(R.id.txtMR);
        txtMPlus = findViewById(R.id.txtMPlus);
        txtMMinus = findViewById(R.id.txtMMinus);
        txtMS = findViewById(R.id.txtMS);
        txtM = findViewById(R.id.txtM);

        btnPercent = findViewById(R.id.btnPercent);
        btnCE = findViewById(R.id.btnCE);
        btnDivision = findViewById(R.id.btndevision);
        btnSquare = findViewById(R.id.btn_square);
        btnSqrt = findViewById(R.id.btnsqrt);
        btnToggleSign = findViewById(R.id.btnct);
    }

    private void addEvents() {
        btnBackCalc.setOnClickListener(v -> finish());

        btnCE.setOnClickListener(v -> clearEntry());
        btnPercent.setOnClickListener(v -> applyPercent());
        btnDivision.setOnClickListener(v -> applyReciprocal());
        btnSquare.setOnClickListener(v -> applySquare());
        btnSqrt.setOnClickListener(v -> applySqrt());
        btnToggleSign.setOnClickListener(v -> toggleSign());

        txtMC.setOnClickListener(v -> memoryClear());
        txtMR.setOnClickListener(v -> memoryRecall());
        txtMPlus.setOnClickListener(v -> memoryAdd());
        txtMMinus.setOnClickListener(v -> memorySubtract());
        txtMS.setOnClickListener(v -> memoryStore());
        txtM.setOnClickListener(v -> showMemoryDialog());
    }

    public void inputData(View view) {
        Button btnClicked = (Button) view;
        String token = btnClicked.getText().toString();

        switch (token) {
            case "+":
                handleOperator("+");
                break;
            case "-":
            case "−":
                handleOperator("-");
                break;
            case "X":
            case "x":
            case "×":
            case "*":
                handleOperator("*");
                break;
            case ":":
            case "÷":
            case "/":
                handleOperator("/");
                break;
            case ".":
                handleDecimalPoint();
                break;
            default:
                handleDigit(token);
                break;
        }
    }

    private void handleDigit(String digit) {
        if (hasError) {
            resetAll();
        }
        if (justEvaluated) {
            txtExpression.setText("");
            pendingOperator = null;
            currentInput = digit;
            justEvaluated = false;
        } else if (waitingForSecondOperand) {
            currentInput = digit;
            waitingForSecondOperand = false;
        } else {
            String digitsOnly = currentInput.replace("-", "").replace(".", "");
            if (digitsOnly.length() >= MAX_INPUT_DIGITS) {
                return;
            }
            if (currentInput.equals("0")) {
                currentInput = digit;
            } else if (currentInput.equals("-0")) {
                currentInput = "-" + digit;
            } else {
                currentInput = currentInput + digit;
            }
        }
        updateDisplay();
    }

    private void handleDecimalPoint() {
        if (hasError) {
            resetAll();
        }
        if (justEvaluated) {
            txtExpression.setText("");
            pendingOperator = null;
            currentInput = "0.";
            justEvaluated = false;
        } else if (waitingForSecondOperand) {
            currentInput = "0.";
            waitingForSecondOperand = false;
        } else if (!currentInput.contains(".")) {
            currentInput = currentInput + ".";
        }
        updateDisplay();
    }

    private void handleOperator(String operator) {
        if (hasError) {
            return;
        }
        double currentVal = parseCurrentValue();

        if (pendingOperator != null && !waitingForSecondOperand) {
            Double result = executeBinaryOperation(firstOperand, currentVal, pendingOperator);
            if (result == null) {
                return;
            }
            firstOperand = result;
            currentInput = formatNumber(result);
        } else {
            firstOperand = currentVal;
        }

        pendingOperator = operator;
        waitingForSecondOperand = true;
        justEvaluated = false;
        txtExpression.setText(formatNumber(firstOperand) + " " + getOperatorSymbol(pendingOperator));
        updateDisplay();
    }

    public void calculate(View view) {
        if (hasError) {
            resetAll();
            updateDisplay();
            return;
        }

        if (pendingOperator != null) {
            double secondOperand = waitingForSecondOperand ? firstOperand : parseCurrentValue();
            Double result = executeBinaryOperation(firstOperand, secondOperand, pendingOperator);
            if (result == null) {
                return;
            }
            txtExpression.setText(formatNumber(firstOperand) + " "
                    + getOperatorSymbol(pendingOperator) + " "
                    + formatNumber(secondOperand) + " =");

            lastOperator = pendingOperator;
            lastSecondOperand = secondOperand;
            firstOperand = result;
            currentInput = formatNumber(result);
            pendingOperator = null;
            waitingForSecondOperand = false;
            justEvaluated = true;
            updateDisplay();
        } else if (justEvaluated && lastOperator != null) {
            double currentVal = parseCurrentValue();
            Double result = executeBinaryOperation(currentVal, lastSecondOperand, lastOperator);
            if (result == null) {
                return;
            }
            txtExpression.setText(formatNumber(currentVal) + " "
                    + getOperatorSymbol(lastOperator) + " "
                    + formatNumber(lastSecondOperand) + " =");
            firstOperand = result;
            currentInput = formatNumber(result);
            updateDisplay();
        } else {
            double currentVal = parseCurrentValue();
            txtExpression.setText(formatNumber(currentVal) + " =");
            currentInput = formatNumber(currentVal);
            justEvaluated = true;
            updateDisplay();
        }
    }

    public void clearData(View view) {
        resetAll();
        updateDisplay();
    }

    private void clearEntry() {
        if (hasError || justEvaluated) {
            resetAll();
        } else {
            currentInput = "0";
            waitingForSecondOperand = false;
        }
        updateDisplay();
    }

    public void backDel(View view) {
        if (hasError) {
            resetAll();
            updateDisplay();
            return;
        }
        if (waitingForSecondOperand) {
            return;
        }
        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
            return;
        }
        if (currentInput.length() > 1) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.equals("-") || currentInput.isEmpty()) {
                currentInput = "0";
            }
        } else {
            currentInput = "0";
        }
        updateDisplay();
    }

    private void toggleSign() {
        if (hasError) {
            return;
        }
        if (currentInput.equals("0") || currentInput.equals("0.")) {
            return;
        }
        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
        if (justEvaluated) {
            firstOperand = parseCurrentValue();
        }
        updateDisplay();
    }

    private void applyPercent() {
        if (hasError) {
            return;
        }
        double currentVal = parseCurrentValue();
        double result;
        if (pendingOperator != null && (pendingOperator.equals("+") || pendingOperator.equals("-"))) {
            result = firstOperand * (currentVal / 100.0);
        } else {
            result = currentVal / 100.0;
        }
        currentInput = formatNumber(result);
        waitingForSecondOperand = false;
        if (pendingOperator == null) {
            txtExpression.setText(currentInput);
        }
        updateDisplay();
    }

    private void applyReciprocal() {
        if (hasError) {
            return;
        }
        double val = parseCurrentValue();
        if (val == 0.0) {
            showError("Cannot divide by 0");
            return;
        }
        double result = 1.0 / val;
        if (pendingOperator == null) {
            txtExpression.setText("1/(" + formatNumber(val) + ")");
            justEvaluated = true;
        }
        currentInput = formatNumber(result);
        waitingForSecondOperand = false;
        updateDisplay();
    }

    private void applySquare() {
        if (hasError) {
            return;
        }
        double val = parseCurrentValue();
        double result = val * val;
        if (Double.isInfinite(result) || Double.isNaN(result)) {
            showError("Overflow");
            return;
        }
        if (pendingOperator == null) {
            txtExpression.setText("sqr(" + formatNumber(val) + ")");
            justEvaluated = true;
        }
        currentInput = formatNumber(result);
        waitingForSecondOperand = false;
        updateDisplay();
    }

    private void applySqrt() {
        if (hasError) {
            return;
        }
        double val = parseCurrentValue();
        if (val < 0.0) {
            showError("Invalid input");
            return;
        }
        double result = Math.sqrt(val);
        if (pendingOperator == null) {
            txtExpression.setText("√(" + formatNumber(val) + ")");
            justEvaluated = true;
        }
        currentInput = formatNumber(result);
        waitingForSecondOperand = false;
        updateDisplay();
    }

    private void memoryClear() {
        memoryValue = 0.0;
        hasMemory = false;
        memoryHistory.clear();
        updateMemoryUI();
    }

    private void memoryRecall() {
        if (!hasMemory) {
            return;
        }
        if (hasError) {
            resetAll();
        }
        currentInput = formatNumber(memoryValue);
        waitingForSecondOperand = false;
        justEvaluated = false;
        updateDisplay();
    }

    private void memoryAdd() {
        if (hasError) {
            return;
        }
        double val = parseCurrentValue();
        memoryValue = hasMemory ? (memoryValue + val) : val;
        hasMemory = true;
        if (memoryHistory.isEmpty()) {
            memoryHistory.add(memoryValue);
        } else {
            memoryHistory.set(0, memoryValue);
        }
        waitingForSecondOperand = true;
        updateMemoryUI();
    }

    private void memorySubtract() {
        if (hasError) {
            return;
        }
        double val = parseCurrentValue();
        memoryValue = hasMemory ? (memoryValue - val) : -val;
        hasMemory = true;
        if (memoryHistory.isEmpty()) {
            memoryHistory.add(memoryValue);
        } else {
            memoryHistory.set(0, memoryValue);
        }
        waitingForSecondOperand = true;
        updateMemoryUI();
    }

    private void memoryStore() {
        if (hasError) {
            return;
        }
        memoryValue = parseCurrentValue();
        hasMemory = true;
        memoryHistory.add(0, memoryValue);
        waitingForSecondOperand = true;
        updateMemoryUI();
    }

    private void showMemoryDialog() {
        if (!hasMemory || memoryHistory.isEmpty()) {
            return;
        }
        String[] items = new String[memoryHistory.size()];
        for (int i = 0; i < memoryHistory.size(); i++) {
            items[i] = formatNumber(memoryHistory.get(i));
        }
        new AlertDialog.Builder(this)
                .setTitle("Memory (M)")
                .setItems(items, (dialog, which) -> {
                    currentInput = formatNumber(memoryHistory.get(which));
                    waitingForSecondOperand = false;
                    justEvaluated = false;
                    hasError = false;
                    updateDisplay();
                })
                .setNeutralButton("MC", (dialog, which) -> memoryClear())
                .setPositiveButton(R.string.str_close, null)
                .show();
    }

    private void updateMemoryUI() {
        int activeColor = ContextCompat.getColor(this, R.color.text_primary);
        int disabledColor = ContextCompat.getColor(this, R.color.calc_mem_disabled);
        int stateColor = hasMemory ? activeColor : disabledColor;

        txtMC.setEnabled(hasMemory);
        txtMR.setEnabled(hasMemory);
        txtM.setEnabled(hasMemory);

        txtMC.setTextColor(stateColor);
        txtMR.setTextColor(stateColor);
        txtM.setTextColor(stateColor);

        if (hasMemory) {
            txtMemoryBadge.setText("M: " + formatNumber(memoryValue));
            txtMemoryBadge.setVisibility(View.VISIBLE);
        } else {
            txtMemoryBadge.setVisibility(View.INVISIBLE);
        }
    }

    private Double executeBinaryOperation(double left, double right, String op) {
        double result;
        switch (op) {
            case "+":
                result = left + right;
                break;
            case "-":
                result = left - right;
                break;
            case "*":
                result = left * right;
                break;
            case "/":
                if (right == 0.0) {
                    showError("Cannot divide by 0");
                    return null;
                }
                result = left / right;
                break;
            default:
                return right;
        }
        if (Double.isInfinite(result) || Double.isNaN(result)) {
            showError("Overflow");
            return null;
        }
        return result;
    }

    private double parseCurrentValue() {
        try {
            return Double.parseDouble(currentInput);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String formatNumber(double value) {
        if (value == 0.0) {
            return "0";
        }
        BigDecimal bd = new BigDecimal(value, MathContext.DECIMAL64).stripTrailingZeros();
        String plain = bd.toPlainString();
        if (plain.length() > 16) {
            return bd.toString();
        }
        return plain;
    }

    private String getOperatorSymbol(String op) {
        switch (op) {
            case "*":
                return "×";
            case "/":
                return "÷";
            case "-":
                return "−";
            default:
                return op;
        }
    }

    private void showError(String message) {
        hasError = true;
        pendingOperator = null;
        waitingForSecondOperand = false;
        justEvaluated = false;
        txtFormula.setText(message);
    }

    private void resetAll() {
        currentInput = "0";
        firstOperand = 0.0;
        pendingOperator = null;
        waitingForSecondOperand = false;
        justEvaluated = false;
        hasError = false;
        lastOperator = null;
        lastSecondOperand = 0.0;
        txtExpression.setText("");
    }

    private void updateDisplay() {
        txtFormula.setText(currentInput);
    }
}
