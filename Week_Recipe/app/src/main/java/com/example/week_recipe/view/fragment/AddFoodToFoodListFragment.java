package com.example.week_recipe.view.fragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.week_recipe.R;

import com.example.week_recipe.model.domain.food.Food;
import com.example.week_recipe.utility.qrCodeInfo.QRCodeFoodInfo;
import com.example.week_recipe.utility.qrCodeInfo.QRCodeInfo;
import com.example.week_recipe.view.adapter.FoodListAdapter;
import com.example.week_recipe.model.domain.food.FoodList;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

@RequiresApi(api = Build.VERSION_CODES.O)
public class AddFoodToFoodListFragment extends Fragment implements QRCodeScanFragment.DecodeQRCodeListener{

    private final static int SCAN_FOOD = 1001;

    private View view;
    private SearchFoodFragment searchFragment;
    private SetFoodInformationFragment setFoodInformationFragment;
    private QRCodeScanFragment qrScanFragment;
    private TextView createFoodTextView;
    private LiveData<FoodList> basicFoodList;
    private FloatingActionButton qrCodeScanButton;

    private boolean isSearching;
    private boolean isScanning;
    private boolean clickFoodImage;
    private boolean needQRCodeInfo;
    private StateListener listener;

    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == SCAN_FOOD) {
                isScanning = false;
                needQRCodeInfo = false;
                qrScanFragment.stopCamera();
                updateFragment();
                qrCodeScanButton.setVisibility(View.VISIBLE);
                showCreateFoodTextView();
            }
        }
    };

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_add_food_to_food_list, container, false);
        return view;
    }

    public void bind(LiveData<FoodList> basicFoodList,LiveData<FoodList> favouriteFoodList,StateListener listener)
    {
        bind(false,basicFoodList, favouriteFoodList, listener);
    }

    public void bind(boolean needReverse,LiveData<FoodList> basicFoodList,LiveData<FoodList> favouriteFoodList,StateListener listener)
    {
        isSearching = true;
        clickFoodImage = false;
        needQRCodeInfo = false;
        searchFragment = FragmentManager.findFragment(view.findViewById(R.id.fragment_addFoodToFoodList_searchFragment));
        setFoodInformationFragment = FragmentManager.findFragment(view.findViewById(R.id.fragment_addFoodToFoodList_setFoodInformationFragment));
        qrScanFragment = FragmentManager.findFragment(view.findViewById(R.id.fragment_addFoodToFoodList_qrScanFragment));
        createFoodTextView = view.findViewById(R.id.fragment_addFoodToFoodList_createFoodTextView);
        qrCodeScanButton = view.findViewById(R.id.fragment_addFoodToFoodList_qrCodeScanButton);
        this.basicFoodList = basicFoodList;
        this.listener = listener;

        searchFragment.bind(needReverse,basicFoodList.getValue(),listener,false,false,true,favouriteFoodList);
        updateFragment();
        updateCreateFoodTextViewVisibility();
        setListener();
    }

    public boolean onBackPressed() {
        if (isSearching)
        {
            return true;
        }
        else if (isScanning) {
            isScanning = false;
            isSearching = true;
            needQRCodeInfo = false;
            qrScanFragment.stopCamera();
            updateFragment();
            qrCodeScanButton.setVisibility(View.VISIBLE);
            return false;
        }
        else
        {
            isSearching = true;
            updateFragment();
            updateCreateFoodTextViewVisibility();
            return false;
        }
    }

    private void setListener()
    {
        basicFoodList.observe(this, new Observer<FoodList>() {
            @Override
            public void onChanged(FoodList foodList) {
                searchFragment.updateBasicFoodList(foodList,true);
            }
        });
        createFoodTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createFood();
            }
        });
        searchFragment.getFoodNameEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                updateCreateFoodTextViewVisibility();
            }
        });
        qrCodeScanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickQRCodeScanButton();
            }
        });
    }

    private void clickQRCodeScanButton()
    {
        if (isScanning){
            return;
        } else {
            isScanning = true;
            needQRCodeInfo = true;
            isSearching = false;
            qrCodeScanButton.setVisibility(View.GONE);
            hidCreateFoodTextView();
            updateFragment();
            qrScanFragment.openCamera(this);
        }
    }

    private void updateCreateFoodTextViewVisibility()
    {
        if (isSearching)
        {
            if (searchFragment.foodNameCanBeUsed())
            {
                showCreateFoodTextView();
            }
            else
            {
                hidCreateFoodTextView();
            }
        }
        else
        {
            showCreateFoodTextView();
        }
    }

    private void showCreateFoodTextView()
    {
        if (createFoodTextView.getVisibility()==View.GONE)
        {
            TranslateAnimation translateAnimation = new TranslateAnimation(
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 1.0f,
                    Animation.RELATIVE_TO_SELF, 0.0f);
            translateAnimation.setDuration(200);
            createFoodTextView.setAnimation(translateAnimation);
            createFoodTextView.setVisibility(View.VISIBLE);
        }
    }

    private void hidCreateFoodTextView()
    {
        if (createFoodTextView.getVisibility()==View.VISIBLE)
        {
            TranslateAnimation translateAnimation = new TranslateAnimation(
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 1.0f);
            translateAnimation.setDuration(200);
            createFoodTextView.setAnimation(translateAnimation);
            createFoodTextView.setVisibility(View.GONE);
        }
    }

    public void updateFragment(boolean isSearching)
    {
        this.isSearching = isSearching;
        updateFragment();
    }

    private void updateFragment()
    {
        if (isSearching)
        {
            searchFragment.getView().setVisibility(View.VISIBLE);
            setFoodInformationFragment.getView().setVisibility(View.GONE);
            qrScanFragment.getView().setVisibility(View.GONE);
        }
        else if (isScanning)
        {
            searchFragment.getView().setVisibility(View.GONE);
            setFoodInformationFragment.getView().setVisibility(View.GONE);
            qrScanFragment.getView().setVisibility(View.VISIBLE);
        }
        else
        {
            qrScanFragment.getView().setVisibility(View.GONE);
            searchFragment.getView().setVisibility(View.GONE);
            setFoodInformationFragment.getView().setVisibility(View.VISIBLE);
        }
    }

    private void createFood()
    {
        if (isSearching)
        {
            isSearching = false;
            setFoodInformationFragment.bind(searchFragment.getFoodNameEditText().getText().toString(),true);
            updateFragment();
        }
        else
        {
            listener.createFood(setFoodInformationFragment.getNewFood());
        }
    }

    public void clearSearchText()
    {
        searchFragment.clearText();
    }

    public FoodList getShowList()
    {
        return searchFragment.getShowList();
    }

    public EditText getFoodNameEditText() {
        if (searchFragment!=null)
        {
            return searchFragment.getFoodNameEditText();
        }
        return null;
    }

    @Override
    public void onDecodeNewInfo(String info) {
        try {
            QRCodeInfo qrCodeInfo = new Gson().fromJson(info, QRCodeInfo.class);
            switch (qrCodeInfo.getInfoType())
            {
                case FOOD:
                    if (needQRCodeInfo) {
                        needQRCodeInfo = false;

                        QRCodeFoodInfo foodInfo = new Gson().fromJson(info, QRCodeFoodInfo.class);
                        Food food = foodInfo.getFood();
                        food = new Food(food.getName(),food.getType(),food.getIngredientsList());

                        setFoodInformationFragment.bind(food,false);

                        Message message = new Message();
                        message.what = SCAN_FOOD;
                        handler.sendMessage(message);
                    }
                    break;
                default:
                    break;
            }
        }
        catch (Exception e)
        {
            System.out.println(e.getMessage());
        }
    }

    public interface StateListener extends FoodListAdapter.OnFoodListItemClickListener{
        void createFood(Food newFood);
    }
}