package com.example.advancedcalculator.module.relation;

import android.content.Context;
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
import com.example.advancedcalculator.module.bean.Relation;
import com.example.advancedcalculator.widget.SingleLineZoomTextView;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class RelationFragment extends BaseFragment implements RelationContract.View {
    private static final String TAG = "RelationFragment";

    @BindView(R.id.rl_screen)
    RelativeLayout mRlScreen;

    @BindView(R.id.tv_call)
    SingleLineZoomTextView mTvCall;

    @BindView(R.id.tv_relation)
    TextView mTvRelation;

    @BindView(R.id.ll_keyboard)
    LinearLayout mLlKeyBoard;

    @BindView(R.id.btn_husband)
    TextView mTvHusband;

    @BindView(R.id.btn_wife)
    TextView mTvWife;

    @BindView(R.id.btn_del)
    RelativeLayout mRlDel;

    @BindView(R.id.btn_AC)
    TextView mTvAC;

    @BindView(R.id.btn_fathter)
    TextView mTvFather;

    @BindView(R.id.btn_mother)
    TextView mTvMother;

    @BindView(R.id.btn_bro1)
    TextView mTvBro1;

    @BindView(R.id.btn_bro2)
    TextView mTvBro2;

    @BindView(R.id.btn_sister1)
    TextView mTvSister1;

    @BindView(R.id.btn_sister2)
    TextView mTvSister2;

    @BindView(R.id.btn_son)
    TextView mTvSon;

    @BindView(R.id.btn_daughter)
    TextView mTvDaughter;

    @BindView(R.id.btn_each_other)
    TextView mTvEachOther;

    @BindView(R.id.btn_equal)
    TextView mTvEqual;

    private static final int MAX_STEPS = 10;

    /**
     * Храним шаги цепочки в списке — удаление и очистка больше не зависят от длины строк
     */
    private final List<String> mRelationSteps = new ArrayList<>();
    private final List<Relation.ResultBean.RelationBean> mRelationList = new ArrayList<>();
    private final RelationPresenter mPresenter = RelationPresenter.newInstance();

    private boolean isReverseMode = false;

    public static RelationFragment newInstance() {
        return new RelationFragment();
    }

    @Override
    public int getLayoutId() {
        return R.layout.relation_fragment;
    }

    @Override
    public void initViews() {
        Context context = getContext();
        if (context != null && mRelationList.isEmpty()) {
            mPresenter.getRelationByJSON(mRelationList, context);
        }
        renderChain();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(getLayoutId(), container, false);
        ButterKnife.bind(this, root);
        initViews();
        return root;
    }

    @OnClick({R.id.btn_husband, R.id.btn_wife, R.id.btn_fathter, R.id.btn_mother,
            R.id.btn_bro1, R.id.btn_bro2, R.id.btn_sister1, R.id.btn_sister2,
            R.id.btn_son, R.id.btn_daughter, R.id.btn_AC, R.id.btn_del})
    public void onClickRelation(View view) {
        switch (view.getId()) {
            case R.id.btn_husband:
                addStep(getString(R.string.husband1));
                break;
            case R.id.btn_wife:
                addStep(getString(R.string.wife1));
                break;
            case R.id.btn_fathter:
                addStep(getString(R.string.father));
                break;
            case R.id.btn_mother:
                addStep(getString(R.string.mother));
                break;
            case R.id.btn_bro1:
                addStep(getString(R.string.brother1));
                break;
            case R.id.btn_bro2:
                addStep(getString(R.string.brother2));
                break;
            case R.id.btn_sister1:
                addStep(getString(R.string.sister1));
                break;
            case R.id.btn_sister2:
                addStep(getString(R.string.sister2));
                break;
            case R.id.btn_son:
                addStep(getString(R.string.son));
                break;
            case R.id.btn_daughter:
                addStep(getString(R.string.daughter));
                break;
            case R.id.btn_AC:
                mRelationSteps.clear();
                mTvCall.setText("");
                break;
            case R.id.btn_del:
                if (!mRelationSteps.isEmpty()) {
                    mRelationSteps.remove(mRelationSteps.size() - 1);
                }
                break;
            default:
                break;
        }
        renderChain();
    }

    @OnClick(R.id.btn_each_other)
    public void onClickEachOther() {
        isReverseMode = !isReverseMode;
        mTvEachOther.setTextColor(getResources().getColor(isReverseMode ? R.color.orange : R.color.grey));
        if (!mRelationSteps.isEmpty()) {
            onClickEqual();
        }
    }

    @OnClick(R.id.btn_equal)
    public void onClickEqual() {
        if (mRelationSteps.isEmpty()) {
            mTvCall.setText(getString(R.string.me));
            return;
        }
        if (mRelationSteps.size() > MAX_STEPS) {
            mTvRelation.setText(getString(R.string.big_count));
            return;
        }

        if (mRelationList.isEmpty() && getContext() != null) {
            mPresenter.getRelationByJSON(mRelationList, getContext());
        }

        StringBuffer chainBuffer = buildChainBuffer();
        String call = mPresenter.getRelationship(chainBuffer, mRelationList);
        Log.e(TAG, "关系：" + chainBuffer + " | 最终称呼：" + call);
        mTvCall.setText(call);
    }

    private void addStep(String relation) {
        if (mRelationSteps.size() < MAX_STEPS) {
            mRelationSteps.add(relation);
        } else {
            mTvRelation.setText(getString(R.string.big_count));
        }
    }

    private void renderChain() {
        if (mRelationSteps.size() > MAX_STEPS) {
            mTvRelation.setText(getString(R.string.big_count));
        } else {
            mTvRelation.setText(buildChainBuffer());
        }
    }

    private StringBuffer buildChainBuffer() {
        String link = getString(R.string.link);
        StringBuffer sb = new StringBuffer(getString(R.string.me));
        for (String step : mRelationSteps) {
            sb.append(link).append(step);
        }
        return sb;
    }
}