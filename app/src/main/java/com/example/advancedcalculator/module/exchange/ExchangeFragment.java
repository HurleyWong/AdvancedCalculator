package com.example.advancedcalculator.module.exchange;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.advancedcalculator.R;
import com.example.advancedcalculator.base.BaseFragment;
import com.example.advancedcalculator.http.OkHttpEngine;
import com.example.advancedcalculator.http.ResultCallback;
import com.example.advancedcalculator.module.adapter.CurrencyAdapter;
import com.example.advancedcalculator.module.bean.Coin;
import com.example.advancedcalculator.module.bean.Currency;
import com.example.advancedcalculator.util.DialogUtils;
import com.example.advancedcalculator.util.ExchangeUtils;
import com.example.advancedcalculator.util.GsonUtils;
import com.example.advancedcalculator.util.TextUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.Request;

public class ExchangeFragment extends BaseFragment implements ExchangeContract.View {
    private static final String TAG = "ExchangeFragment";

    @BindView(R.id.ll_country)
    LinearLayout mLlCountry;

    @BindView(R.id.img_flag1)
    ImageView mIvFlag1;

    @BindView(R.id.country_title1)
    TextView mTvTitle1;

    @BindView(R.id.country_money1)
    TextView mTvMoney1;

    @BindView(R.id.country_coin_type1)
    TextView mTvCoinType1;

    @BindView(R.id.img_flag2)
    ImageView mIvFlag2;

    @BindView(R.id.country_title2)
    TextView mTvTitle2;

    @BindView(R.id.country_money2)
    TextView mTvMoney2;

    @BindView(R.id.country_coin_type2)
    TextView mTvCoinType2;

    @BindView(R.id.img_flag3)
    ImageView mIvFlag3;

    @BindView(R.id.country_title3)
    TextView mTvTitle3;

    @BindView(R.id.country_money3)
    TextView mTvMoney3;

    @BindView(R.id.country_coin_type3)
    TextView mTvCoinType3;

    @BindView(R.id.ll_keyboard)
    LinearLayout mLlKeyBoard;

    @BindView(R.id.btn_7)
    TextView mTvBtn7;

    @BindView(R.id.btn_4)
    TextView mTvBtn4;

    @BindView(R.id.btn_0)
    TextView mTvBtn0;

    @BindView(R.id.btn_8)
    TextView mTvBtn8;

    @BindView(R.id.btn_5)
    TextView mTvBtn5;

    @BindView(R.id.btn_2)
    TextView mTvBtn2;

    @BindView(R.id.btn_empty)
    TextView mTvBtnEmpty;

    @BindView(R.id.btn_9)
    TextView mTvBtn9;

    @BindView(R.id.btn_6)
    TextView mTvBtn6;

    @BindView(R.id.btn_3)
    TextView mTvBtn3;

    @BindView(R.id.btn_point)
    TextView mTvBtnPoint;

    @BindView(R.id.btn_AC)
    TextView mTvBtnAC;

    @BindView(R.id.btn_del)
    RelativeLayout mRlBtnDel;

    @BindView(R.id.divide_vertical1)
    View mViewDivide1;

    @BindView(R.id.ll_column1)
    LinearLayout mLlColumn1;

    @BindView(R.id.rl_country1)
    RelativeLayout mRlCountry1;

    @BindView(R.id.rl_country2)
    RelativeLayout mRlCountry2;

    @BindView(R.id.rl_country3)
    RelativeLayout mRlCountry3;

    private final StringBuffer mMoney = new StringBuffer();

    private static final String PATH = "http://op.juhe.cn/onebox/exchange/currency?key=";
    private static final String KEY = "e179779db8e8afee7e459cc5af3f7b5b";
    private final String baseUrl = PATH + KEY;

    private boolean isAdd = true;
    private int mClickItem = 1;
    private final int maxDecimal = 4;

    /**
     * Кэш курсов вида "CNY_USD" -> rate, чтобы не отправлять сетевой запрос при каждом нажатии цифры
     */
    private final Map<String, Double> mRateCache = new HashMap<>();

    private CurrencyAdapter mAdapter;
    private final ExchangePresenter mPresenter = ExchangePresenter.newInstance();

    public static ExchangeFragment newInstance() {
        return new ExchangeFragment();
    }

    @Override
    public int getLayoutId() {
        return R.layout.exchange_rate_fragment;
    }

    @Override
    public void initViews() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(getLayoutId(), container, false);
        ButterKnife.bind(this, root);

        final ViewGroup.LayoutParams layoutParams = mViewDivide1.getLayoutParams();
        mViewDivide1.post(new Runnable() {
            @Override
            public void run() {
                layoutParams.height = mViewDivide1.getHeight() * 3 / 4;
                mViewDivide1.setLayoutParams(layoutParams);
            }
        });

        highlightActiveRow(1);
        return root;
    }

    @OnClick({R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4, R.id.btn_5, R.id.btn_6,
            R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_point, R.id.btn_AC, R.id.btn_del, R.id.btn_empty,
            R.id.rl_country1, R.id.rl_country2, R.id.rl_country3})
    public void onClickNum(View view) {
        int id = view.getId();

        if (id == R.id.btn_AC) {
            mMoney.setLength(0);
            isAdd = true;
            mPresenter.onClickAC(mTvMoney1, mTvMoney2, mTvMoney3);
            return;
        }

        if (id == R.id.rl_country1 || id == R.id.rl_country2 || id == R.id.rl_country3) {
            int newItem = (id == R.id.rl_country1) ? 1 : (id == R.id.rl_country2 ? 2 : 3);
            if (mClickItem != newItem) {
                mClickItem = newItem;
                mMoney.setLength(0);
                isAdd = true;
                highlightActiveRow(mClickItem);
            }
            return;
        }

        if (id == R.id.btn_del) {
            if (mMoney.length() > 0) {
                mMoney.deleteCharAt(mMoney.length() - 1);
                isAdd = true;
            }
        } else if (isAdd) {
            handleInputKey(id);
        }

        if (mMoney.length() == 0) {
            mPresenter.onClickAC(mTvMoney1, mTvMoney2, mTvMoney3);
            return;
        }

        double currentMoney;
        try {
            currentMoney = Double.parseDouble(mMoney.toString());
        } catch (NumberFormatException e) {
            return;
        }

        if (TextUtils.howManyDecimal(currentMoney) > maxDecimal) {
            mMoney.deleteCharAt(mMoney.length() - 1);
            isAdd = false;
            return;
        }

        TextView activeMoneyView = getMoneyView(mClickItem);
        activeMoneyView.setText(mMoney.toString());
        convertFromActive(currentMoney, mClickItem);
    }

    private void handleInputKey(int id) {
        switch (id) {
            case R.id.btn_0:
            case R.id.btn_empty:
                if (mMoney.length() == 0) {
                    mMoney.append("0");
                } else if (mMoney.charAt(0) != '0' || mMoney.toString().contains(".")) {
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
                if (mMoney.length() == 1 && mMoney.charAt(0) == '0') {
                    mMoney.setLength(0);
                }
                mMoney.append(getDigitById(id));
                break;
            case R.id.btn_point:
                if (!mMoney.toString().contains(".")) {
                    if (mMoney.length() == 0) {
                        mMoney.append("0");
                    }
                    mMoney.append(".");
                }
                break;
            default:
                break;
        }
    }

    private String getDigitById(int id) {
        if (id == R.id.btn_1) return "1";
        if (id == R.id.btn_2) return "2";
        if (id == R.id.btn_3) return "3";
        if (id == R.id.btn_4) return "4";
        if (id == R.id.btn_5) return "5";
        if (id == R.id.btn_6) return "6";
        if (id == R.id.btn_7) return "7";
        if (id == R.id.btn_8) return "8";
        return "9";
    }

    private void convertFromActive(double sourceAmount, int sourceIndex) {
        String sourceCode = getTitleView(sourceIndex).getText().toString();
        for (int targetIndex = 1; targetIndex <= 3; targetIndex++) {
            if (targetIndex == sourceIndex) {
                continue;
            }
            String targetCode = getTitleView(targetIndex).getText().toString();
            fetchAndApplyRate(sourceCode, targetCode, sourceAmount, getMoneyView(targetIndex));
        }
    }

    private void fetchAndApplyRate(final String fromCoin, final String toCoin,
                                   final double amount, final TextView targetView) {
        final String pairKey = fromCoin + "_" + toCoin;
        Double cachedRate = mRateCache.get(pairKey);
        if (cachedRate != null) {
            double exchanged = ExchangeUtils.showExchangedMoney(amount, cachedRate);
            formatAndSetMoney(targetView, exchanged);
            return;
        }

        String url = ExchangeUtils.getUrl(baseUrl, fromCoin, toCoin);
        OkHttpEngine.getInstance().getAsynHttp(url, new ResultCallback() {
            @Override
            public void onError(Request request, Exception e) {
                Log.e(TAG, "Exchange request failed for " + pairKey, e);
            }

            @Override
            public void onResponse(String str) throws IOException {
                if (!isAdded()) {
                    return;
                }
                Currency currency = GsonUtils.getObject(str, Currency.class);
                if (!mPresenter.isResultRight(currency) || currency.getResult() == null || currency.getResult().isEmpty()) {
                    if (getActivity() != null && currency != null) {
                        DialogUtils.showAlertDialog(getActivity(), null, currency.getReason());
                    }
                    mPresenter.onClickAC(mTvMoney1, mTvMoney2, mTvMoney3);
                    return;
                }

                double rate = Double.parseDouble(currency.getResult().get(0).getResult());
                mRateCache.put(pairKey, rate);
                double exchanged = ExchangeUtils.showExchangedMoney(amount, rate);
                formatAndSetMoney(targetView, exchanged);
            }
        });
    }

    private void formatAndSetMoney(TextView targetView, double value) {
        if (value == 0.0) {
            targetView.setText("0");
        } else if (TextUtils.howManyDecimal(value) <= maxDecimal) {
            targetView.setText(String.valueOf(value));
        } else {
            targetView.setText(String.valueOf(TextUtils.saveFourDecimal(value)));
        }
    }

    private TextView getTitleView(int index) {
        if (index == 1) return mTvTitle1;
        if (index == 2) return mTvTitle2;
        return mTvTitle3;
    }

    private TextView getMoneyView(int index) {
        if (index == 1) return mTvMoney1;
        if (index == 2) return mTvMoney2;
        return mTvMoney3;
    }

    private void highlightActiveRow(int activeIndex) {
        mRlCountry1.setAlpha(activeIndex == 1 ? 1.0f : 0.7f);
        mRlCountry2.setAlpha(activeIndex == 2 ? 1.0f : 0.7f);
        mRlCountry3.setAlpha(activeIndex == 3 ? 1.0f : 0.7f);
    }

    @OnClick({R.id.country_title1, R.id.country_title2, R.id.country_title3})
    public void onClickCountry(TextView textView) {
        Context context = getContext();
        if (context == null || getActivity() == null) {
            return;
        }
        final List<Coin.ResultBean.ListBean> coinList = new ArrayList<>();
        mPresenter.getCoinFromLocal(coinList, context);

        TextView coinNameView;
        int id = textView.getId();
        if (id == R.id.country_title1) {
            coinNameView = mTvCoinType1;
        } else if (id == R.id.country_title2) {
            coinNameView = mTvCoinType2;
        } else {
            coinNameView = mTvCoinType3;
        }

        DialogUtils.showCoinDialog(getActivity(), getString(R.string.currency_dialog_title),
                textView, coinNameView, mAdapter, coinList,
                mTvTitle1, mTvTitle2, mTvTitle3, mTvMoney1, mTvMoney2, mTvMoney3, mClickItem);
    }
}