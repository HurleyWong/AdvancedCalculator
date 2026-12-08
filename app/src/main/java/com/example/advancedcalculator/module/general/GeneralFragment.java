package com.example.advancedcalculator.module.general;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.advancedcalculator.R;
import com.example.advancedcalculator.base.BaseFragment;
import com.example.advancedcalculator.util.CalculatorUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class GeneralFragment extends BaseFragment implements GeneralContract.View {
    private static final String TAG = "GeneralFragment";

    @BindView(R.id.rl_screen)
    RelativeLayout mRlScreen;

    @BindView(R.id.tv_num)
    TextView mTvNum;

    @BindView(R.id.ll_keyboard)
    LinearLayout mLlKeyBoard;

    @BindView(R.id.btn_AC)
    TextView mBtnAC;

    @BindView(R.id.btn_7)
    TextView mBtn7;

    @BindView(R.id.btn_4)
    TextView mBtn4;

    @BindView(R.id.btn_1)
    TextView mBtn1;

    @BindView(R.id.btn_del)
    RelativeLayout mBtnDel;

    @BindView(R.id.btn_8)
    TextView mBtn8;

    @BindView(R.id.btn_5)
    TextView mBtn5;

    @BindView(R.id.btn_2)
    TextView mBtn2;

    @BindView(R.id.btn_0)
    TextView mBtn0;

    @BindView(R.id.btn_divide)
    TextView mBtnDivide;

    @BindView(R.id.btn_9)
    TextView mBtn9;

    @BindView(R.id.btn_6)
    TextView mBtn6;

    @BindView(R.id.btn_3)
    TextView mBtn3;

    @BindView(R.id.btn_point)
    TextView mBtnPoint;

    @BindView(R.id.btn_multiply)
    TextView mBtnMultiply;

    @BindView(R.id.btn_subtract)
    TextView mBtnSub;

    @BindView(R.id.btn_add)
    TextView mBtnAdd;

    @BindView(R.id.btn_equal)
    TextView mBtnEqual;

    private final StringBuffer mMoney = new StringBuffer();
    private StringBuffer result = new StringBuffer();
    private String num = "0";

    private boolean isCal = false;
    private boolean isDelete = true;
    private boolean isAddNum = true;

    private final GeneralPresenter mPresenter = GeneralPresenter.newInstance();

    public static GeneralFragment newInstance() {
        return new GeneralFragment();
    }

    @Override
    public int getLayoutId() {
        return R.layout.general_fragment;
    }

    @Override
    public void initViews() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(getLayoutId(), container, false);
        ButterKnife.bind(this, root);
        return root;
    }

    @OnClick({R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4, R.id.btn_5, R.id.btn_6,
            R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_point, R.id.btn_add, R.id.btn_subtract, R.id.btn_multiply,
            R.id.btn_divide, R.id.btn_percent, R.id.btn_equal, R.id.btn_del, R.id.btn_AC})
    public void onClickNum(View view) {
        int id = view.getId();

        // Повторное нажатие "=" сразу после расчёта не дублирует "=результат"
        if (id == R.id.btn_equal && isCal) {
            return;
        }

        if (isCal) {
            mMoney.setLength(0);
            mMoney.append(num);
            isCal = false;
        }

        switch (id) {
            case R.id.btn_AC:
                mMoney.setLength(0);
                num = "0";
                isAddNum = true;
                isDelete = true;
                break;

            case R.id.btn_0:
                if (!isAddNum) {
                    mMoney.setLength(0);
                    isAddNum = true;
                }
                if (mMoney.length() == 0) {
                    mMoney.append("0");
                } else if (mMoney.charAt(0) != '0' || mMoney.toString().contains(getString(R.string.point))) {
                    mMoney.append("0");
                }
                break;

            case R.id.btn_1:
            case R.id.btn_2:
            case R.id.btn_3:
            case R.id.btn_4:
            case R.id.btn_5:
            case R.id.btn_6:
            case R.id.btn_7:
            case R.id.btn_8:
            case R.id.btn_9:
                appendDigit(((TextView) view).getText().toString());
                break;

            case R.id.btn_point:
                if (!isAddNum) {
                    mMoney.setLength(0);
                    isAddNum = true;
                }
                if (mMoney.length() == 0) {
                    mMoney.append("0");
                }
                mPresenter.addZeroIfChar(mMoney);
                if (mPresenter.isAddPointOrNot(mMoney)) {
                    mMoney.append(".");
                }
                break;

            case R.id.btn_del:
                if (!isDelete) {
                    isDelete = true;
                } else if (mMoney.length() > 0) {
                    mMoney.deleteCharAt(mMoney.length() - 1);
                }
                break;

            case R.id.btn_add:
                appendOperator("+");
                break;

            case R.id.btn_subtract:
                appendOperator("-");
                break;

            case R.id.btn_multiply:
                appendOperator("*");
                break;

            case R.id.btn_divide:
                appendOperator("÷");
                break;

            case R.id.btn_percent:
                applyPercent();
                break;

            case R.id.btn_equal:
                evaluateExpression();
                break;

            default:
                break;
        }

        updateDisplay();
    }

    private void appendDigit(String digit) {
        if (!isAddNum) {
            mMoney.setLength(0);
            isAddNum = true;
        }
        if (mMoney.length() == 1 && mMoney.charAt(0) == '0') {
            mMoney.setLength(0);
        }
        mMoney.append(digit);
    }

    private void appendOperator(String operator) {
        isAddNum = true;
        if (mMoney.length() == 0) {
            mMoney.append("0");
        } else {
            mPresenter.addZeroIfPoint(mMoney);
        }
        mPresenter.deleteLastStr(mMoney);
        mMoney.append(operator);
    }

    private void applyPercent() {
        if (mMoney.length() == 0) {
            return;
        }
        String last = mMoney.substring(mMoney.length() - 1);
        if (last.equals(getString(R.string.add))
                || last.equals(getString(R.string.subtract))
                || last.equals(getString(R.string.multiply))
                || last.equals(getString(R.string.divide))
                || last.equals(getString(R.string.equal))) {
            return;
        }
        String strLastNum = mPresenter.getLastNum(mMoney);
        try {
            BigDecimal value = new BigDecimal(strLastNum)
                    .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
            mPresenter.deleteLastNum(mMoney);
            mMoney.append(value.toPlainString());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid number for percent: " + strLastNum, e);
        }
    }

    private void evaluateExpression() {
        if (mMoney.length() == 0) {
            return;
        }
        mPresenter.changeIfLastIsChar(mMoney);
        if (mMoney.charAt(0) == '-') {
            mMoney.insert(0, "0");
        }
        try {
            num = CalculatorUtils.calculate(CalculatorUtils.Suffix(mMoney));
            mMoney.append("=").append(num);
            isCal = true;
            isDelete = false;
            isAddNum = false;
        } catch (Exception e) {
            Log.e(TAG, "Calculation error", e);
            mMoney.setLength(0);
            num = "0";
            mTvNum.setText("Error");
        }
    }

    private void updateDisplay() {
        if (mMoney.length() > 0) {
            mBtnAC.setText("C");
            result = mPresenter.replaceMultiply(mMoney, "*", "x");
            mTvNum.setText(result);
        } else {
            mBtnAC.setText("AC");
            mTvNum.setText("0");
        }
    }
}