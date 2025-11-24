package com.example.cw1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;   // hiển thị biểu thức
    private TextView tvResult;    // hiển thị kết quả (sau khi bấm =)

    private final StringBuilder current = new StringBuilder(); // số đang nhập (b hoặc a)
    private BigDecimal a = null, b = null;
    private Character op = null;  // '+', '-', '*', '/'
    private boolean justComputed = false; // vừa bấm "=" xong

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvResult  = findViewById(R.id.tvResult);

        tvDisplay.setText("Enter Values");
        tvResult.setText("0");

        // các phím số
        int[] numIds = { R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9 };
        for (int id : numIds) {
            findViewById(id).setOnClickListener(v ->
                    onDigit(((Button) v).getText().toString()));
        }

        // toán tử
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOp('+'));
        findViewById(R.id.btnSub).setOnClickListener(v -> onOp('-'));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOp('*'));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOp('/'));

        // bằng & clear
        findViewById(R.id.btnEq).setOnClickListener(v -> onEquals());
        findViewById(R.id.btnC).setOnClickListener(v -> clearAll());
    }

    /* ====== XỬ LÝ NHẬP ====== */

    private void onDigit(String d) {
        // Nếu vừa bấm "=" xong mà chưa chọn toán tử -> reset
        if (justComputed && op == null) clearAll();
        justComputed = false;

        // loại bỏ 0 đầu
        if (current.length() == 1 && current.charAt(0) == '0' && !d.equals("0")) {
            current.setLength(0);
        }
        current.append(d);
        updateDisplay();
    }

    private void onOp(char newOp) {
        if (a == null) {
            if (current.length() == 0) return;
            a = new BigDecimal(current.toString());
        } else if (op != null && current.length() > 0) {
            // nếu có a, op, b -> thực hiện phép cũ rồi tiếp tục
            computeOnce();
            a = safeParse(tvResult.getText().toString(), a);
        }
        op = newOp;
        current.setLength(0);
        justComputed = false;
        updateDisplay();
    }

    private void onEquals() {
        if (a == null || op == null || current.length() == 0) return;
        computeOnce();
        op = null;
        current.setLength(0);
        justComputed = true;
    }

    /* ====== TÍNH TOÁN ====== */

    private void computeOnce() {
        b = new BigDecimal(current.toString());
        try {
            BigDecimal r;
            switch (op) {
                case '+': r = a.add(b); break;
                case '-': r = a.subtract(b); break;
                case '*': r = a.multiply(b); break;
                case '/':
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        tvResult.setText("Error: /0");
                        resetState();
                        return;
                    }
                    r = a.divide(b, 6, RoundingMode.HALF_UP); break;
                default: return;
            }

            String result = r.stripTrailingZeros().toPlainString();
            tvResult.setText(a.toPlainString() + " " + op + " " + b.toPlainString() + " = " + result);

            a = r;  // chuẩn bị cho phép tính tiếp theo
            b = null; op = null; current.setLength(0);
        } catch (Exception e) {
            tvResult.setText("Error");
            resetState();
        }
    }

    /* ====== HIỂN THỊ ====== */

    private void updateDisplay() {
        String left  = (a != null) ? a.toPlainString() : "";
        String oper  = (op != null) ? " " + op + " " : (left.isEmpty() ? "" : " ");
        String right = current.toString();
        String expr  = (left + oper + right).trim();
        tvResult.setText(expr.isEmpty() ? "0" : expr);
        tvDisplay.setText("Enter Values");
    }

    private void clearAll() {
        a = null; b = null; op = null; current.setLength(0); justComputed = false;
        tvDisplay.setText("Enter Values");
        tvResult.setText("0");
    }

    private void resetState() {
        a = null; b = null; op = null; current.setLength(0); justComputed = false;
    }

    private BigDecimal safeParse(String s, BigDecimal fallback) {
        try { return new BigDecimal(s); } catch (Exception e) { return fallback; }
    }
}
