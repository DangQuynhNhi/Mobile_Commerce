package com.dangquynhnhi.talent_k24411;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class AmountTaxActivity extends AppCompatActivity {

    // Theo Nghị định 161/2026/NĐ-CP (áp dụng từ 01/07/2026): lương cơ sở / mức tham chiếu = 2.53 triệu/tháng
    private static final double BASE_SALARY_2026 = 2.53;
    private static final double CAP_BHXH_BHYT_2026 = 20.0 * BASE_SALARY_2026; // 50.6 triệu/tháng

    // Trần đóng BHTN = 20 x lương tối thiểu vùng năm 2026 (đơn vị: triệu đồng/tháng)
    // Vùng I: 5.31tr, Vùng II: 4.73tr, Vùng III: 4.14tr, Vùng IV: 3.70tr
    private static final double[] CAP_BHTN_BY_REGION_2026 = {106.2, 94.6, 82.8, 74.0};

    // Tỷ lệ đóng bảo hiểm bắt buộc của người lao động năm 2026
    private static final double RATE_BHXH = 0.08;
    private static final double RATE_BHYT = 0.015;
    private static final double RATE_BHTN = 0.01;

    // Mức giảm trừ gia cảnh thuế TNCN năm 2026 (đơn vị: triệu đồng/tháng)
    private static final double PERSONAL_DEDUCTION_2026 = 15.5;
    private static final double DEPENDENT_DEDUCTION_2026 = 6.2;

    TextInputLayout tilSalary;
    TextInputLayout tilDependents;
    TextInputEditText edtSalary;
    TextInputEditText edtDependents;
    Spinner spnRegion;
    TextView txtNetSalary;
    TextView txtAmountTax;

    Button btnClose;
    MaterialButton btnTaxSimple;
    MaterialButton btnTaxFull;
    MaterialButton btnDepMinus;
    MaterialButton btnDepPlus;
    ImageButton btnBack;

    MaterialCardView cardTaxDetail;
    TextView tvDetailGross;
    TextView tvDetailBhxh;
    TextView tvDetailBhyt;
    TextView tvDetailBhtnLabel;
    TextView tvDetailBhtn;
    TextView tvDetailTotalIns;
    TextView tvDetailPersonalDed;
    TextView tvDetailDepLabel;
    TextView tvDetailDepDed;
    TextView tvDetailTaxable;

    View layoutKpiCards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
        playEntranceAnimations();
    }

    private void addEvents() {
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processCloseActivity();
            }
        });

        btnBack.setOnClickListener(v -> finish());
        btnTaxSimple.setOnClickListener(this::doTaxSimple);
        btnTaxFull.setOnClickListener(this::doTaxFull);

        btnDepMinus.setOnClickListener(v -> {
            int current = parseDependents();
            if (current > 0) {
                edtDependents.setText(String.valueOf(current - 1));
            }
        });

        btnDepPlus.setOnClickListener(v -> {
            int current = parseDependents();
            edtDependents.setText(String.valueOf(current + 1));
        });
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_ask_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.str_ask_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
    private void addViews() {
        tilSalary = findViewById(R.id.tilSalary);
        tilDependents = findViewById(R.id.tilDependents);
        edtSalary = findViewById(R.id.editTextNumber);
        edtDependents = findViewById(R.id.edtDependents);
        spnRegion = findViewById(R.id.spnRegion);
        txtNetSalary = findViewById(R.id.net_salary);
        txtAmountTax = findViewById(R.id.textViewTaxAmount);

        btnClose = findViewById(R.id.btnClose);
        btnBack = findViewById(R.id.btnBackTax);
        btnTaxSimple = findViewById(R.id.btnTaxSimple);
        btnTaxFull = findViewById(R.id.btnTaxFull);
        btnDepMinus = findViewById(R.id.btnDepMinus);
        btnDepPlus = findViewById(R.id.btnDepPlus);

        layoutKpiCards = findViewById(R.id.layoutKpiCards);
        cardTaxDetail = findViewById(R.id.cardTaxDetail);
        tvDetailGross = findViewById(R.id.tvDetailGross);
        tvDetailBhxh = findViewById(R.id.tvDetailBhxh);
        tvDetailBhyt = findViewById(R.id.tvDetailBhyt);
        tvDetailBhtnLabel = findViewById(R.id.tvDetailBhtnLabel);
        tvDetailBhtn = findViewById(R.id.tvDetailBhtn);
        tvDetailTotalIns = findViewById(R.id.tvDetailTotalIns);
        tvDetailPersonalDed = findViewById(R.id.tvDetailPersonalDed);
        tvDetailDepLabel = findViewById(R.id.tvDetailDepLabel);
        tvDetailDepDed = findViewById(R.id.tvDetailDepDed);
        tvDetailTaxable = findViewById(R.id.tvDetailTaxable);
    }

    private void playEntranceAnimations() {
        float density = getResources().getDisplayMetrics().density;
        View[] views = {
                findViewById(R.id.tvTaxHeaderTitle),
                findViewById(R.id.tvTaxHeaderSubtitle),
                findViewById(R.id.cardTaxInput),
                layoutKpiCards
        };
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            v.setAlpha(0f);
            v.setTranslationY(24f * density);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 75L)
                    .setDuration(420)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    public void doTaxSimple(View view) {
        Double salaryObj = parseSalary();
        if (salaryObj == null) return;

        hideSoftKeyboard();
        String unit = getString(R.string.str_unit_million);
        int salary = (int) Math.round(salaryObj);
        int tax = getAmountTaxSimple(salary);
        int netSalary = salary - tax;

        txtAmountTax.setText(String.format(Locale.US, "%d %s", tax, unit));
        txtNetSalary.setText(String.format(Locale.US, "%d %s", netSalary, unit));
        animateViewPop(layoutKpiCards);
        cardTaxDetail.setVisibility(View.GONE);
    }

    public void doTaxFull(View view) {
        Double grossObj = parseSalary();
        if (grossObj == null) return;

        hideSoftKeyboard();
        String unit = getString(R.string.str_unit_million);
        int dependents = parseDependents();
        int regionIndex = spnRegion.getSelectedItemPosition();

        TaxResult r = calculateTaxFull(grossObj, dependents, regionIndex);

        txtAmountTax.setText(String.format(Locale.US, "%.3f %s", r.tax, unit));
        txtNetSalary.setText(String.format(Locale.US, "%.3f %s", r.netSalary, unit));

        tvDetailGross.setText(String.format(Locale.US, "%.2f %s", r.grossSalary, unit));
        tvDetailBhxh.setText(String.format(Locale.US, "-%.3f %s", r.bhxh, unit));
        tvDetailBhyt.setText(String.format(Locale.US, "-%.3f %s", r.bhyt, unit));
        tvDetailBhtnLabel.setText(getString(R.string.str_detail_bhtn_fmt, r.capBhtn));
        tvDetailBhtn.setText(String.format(Locale.US, "-%.3f %s", r.bhtn, unit));
        tvDetailTotalIns.setText(String.format(Locale.US, "-%.3f %s", r.totalInsurance, unit));
        tvDetailPersonalDed.setText(String.format(Locale.US, "-%.1f %s", PERSONAL_DEDUCTION_2026, unit));
        tvDetailDepLabel.setText(getString(R.string.str_detail_dep_ded_fmt, dependents));
        tvDetailDepDed.setText(String.format(Locale.US, "-%.1f %s", r.dependentDeduction, unit));
        tvDetailTaxable.setText(String.format(Locale.US, "%.3f %s", r.taxableIncome, unit));

        animateViewPop(layoutKpiCards);
        if (cardTaxDetail.getVisibility() != View.VISIBLE) {
            float density = getResources().getDisplayMetrics().density;
            cardTaxDetail.setAlpha(0f);
            cardTaxDetail.setTranslationY(20f * density);
            cardTaxDetail.setVisibility(View.VISIBLE);
            cardTaxDetail.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(300)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void animateViewPop(View view) {
        view.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(90)
                .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(120).start())
                .start();
    }

    private void hideSoftKeyboard() {
        View current = getCurrentFocus();
        if (current != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(current.getWindowToken(), 0);
            }
        }
    }

    private Double parseSalary() {
        tilSalary.setError(null);
        CharSequence raw = edtSalary.getText();
        String input = raw == null ? "" : raw.toString().trim();
        if (input.isEmpty()) {
            tilSalary.setError(getString(R.string.str_error_empty_salary));
            return null;
        }
        try {
            double salary = Double.parseDouble(input);
            if (salary < 0) {
                tilSalary.setError(getString(R.string.str_error_invalid_salary));
                return null;
            }
            return salary;
        } catch (NumberFormatException e) {
            tilSalary.setError(getString(R.string.str_error_invalid_number));
            return null;
        }
    }

    private int parseDependents() {
        tilDependents.setError(null);
        CharSequence raw = edtDependents.getText();
        String input = raw == null ? "" : raw.toString().trim();
        if (input.isEmpty()) {
            edtDependents.setText("0");
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(input));
        } catch (NumberFormatException e) {
            tilDependents.setError(getString(R.string.str_error_invalid_dependents));
            return 0;
        }
    }

    /**
     * Tính thuế TNCN lũy tiến từng phần theo biểu thuế 5 bậc mới nhất năm 2026 của Việt Nam.
     * Không trừ giảm trừ gia cảnh hay bảo hiểm.
     * Đơn vị tham số salary và kết quả trả về: triệu đồng/tháng.
     */
    int getAmountTaxSimple(int salary) {
        return (int) Math.round(calculateProgressiveTax2026(salary));
    }

    /**
     * Tính thuế TNCN đầy đủ theo luật năm 2026 của Việt Nam:
     * - Trừ bảo hiểm bắt buộc của người lao động (BHXH 8%, BHYT 1.5%, BHTN 1%) theo mức trần 2026
     * - Trừ giảm trừ gia cảnh (bản thân 15.5tr, mỗi người phụ thuộc 6.2tr)
     * - Tính thuế lũy tiến từng phần 5 bậc trên thu nhập tính thuế
     */
    TaxResult calculateTaxFull(double grossSalary, int dependents, int regionIndex) {
        int safeRegion = Math.max(0, Math.min(regionIndex, CAP_BHTN_BY_REGION_2026.length - 1));
        double capBhtn = CAP_BHTN_BY_REGION_2026[safeRegion];

        double baseBhxhBhyt = Math.min(grossSalary, CAP_BHXH_BHYT_2026);
        double baseBhtn = Math.min(grossSalary, capBhtn);

        double bhxh = baseBhxhBhyt * RATE_BHXH;
        double bhyt = baseBhxhBhyt * RATE_BHYT;
        double bhtn = baseBhtn * RATE_BHTN;
        double totalInsurance = bhxh + bhyt + bhtn;

        double dependentDeduction = Math.max(0, dependents) * DEPENDENT_DEDUCTION_2026;
        double totalDeduction = PERSONAL_DEDUCTION_2026 + dependentDeduction;

        double taxableIncome = Math.max(0.0, grossSalary - totalInsurance - totalDeduction);
        double tax = calculateProgressiveTax2026(taxableIncome);
        double netSalary = grossSalary - totalInsurance - tax;

        return new TaxResult(
                grossSalary, capBhtn, bhxh, bhyt, bhtn, totalInsurance,
                dependentDeduction, taxableIncome, tax, netSalary
        );
    }

    /**
     * Biểu thuế lũy tiến từng phần 5 bậc áp dụng năm 2026 (đơn vị: triệu đồng/tháng):
     * - Bậc 1: đến 10tr -> 5%
     * - Bậc 2: trên 10tr đến 30tr -> 10%
     * - Bậc 3: trên 30tr đến 60tr -> 20%
     * - Bậc 4: trên 60tr đến 100tr -> 30%
     * - Bậc 5: trên 100tr -> 35%
     */
    private double calculateProgressiveTax2026(double taxableIncome) {
        if (taxableIncome <= 0) {
            return 0.0;
        }
        if (taxableIncome <= 10) {
            return taxableIncome * 0.05;
        } else if (taxableIncome <= 30) {
            return 10 * 0.05 + (taxableIncome - 10) * 0.10;
        } else if (taxableIncome <= 60) {
            return 10 * 0.05 + 20 * 0.10 + (taxableIncome - 30) * 0.20;
        } else if (taxableIncome <= 100) {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + (taxableIncome - 60) * 0.30;
        } else {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + 40 * 0.30 + (taxableIncome - 100) * 0.35;
        }
    }

    static class TaxResult {
        final double grossSalary;
        final double capBhtn;
        final double bhxh;
        final double bhyt;
        final double bhtn;
        final double totalInsurance;
        final double dependentDeduction;
        final double taxableIncome;
        final double tax;
        final double netSalary;

        TaxResult(
                double grossSalary,
                double capBhtn,
                double bhxh,
                double bhyt,
                double bhtn,
                double totalInsurance,
                double dependentDeduction,
                double taxableIncome,
                double tax,
                double netSalary
        ) {
            this.grossSalary = grossSalary;
            this.capBhtn = capBhtn;
            this.bhxh = bhxh;
            this.bhyt = bhyt;
            this.bhtn = bhtn;
            this.totalInsurance = totalInsurance;
            this.dependentDeduction = dependentDeduction;
            this.taxableIncome = taxableIncome;
            this.tax = tax;
            this.netSalary = netSalary;
        }
    }
}
