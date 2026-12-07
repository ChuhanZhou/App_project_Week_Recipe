package com.example.week_recipe.view.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import com.example.week_recipe.R;
import com.example.week_recipe.dao.realtimeDBS.RealtimeDBController;
import com.example.week_recipe.model.domain.user.UserSetting;
import com.example.week_recipe.utility.MyString;
import com.example.week_recipe.view.activity.HomePageActivity;
import com.example.week_recipe.view.activity.LoginActivity;
import com.example.week_recipe.viewModel.AddFoodToMyDailyRecipeListViewModel;
import com.example.week_recipe.viewModel.SettingsViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

@RequiresApi(api = Build.VERSION_CODES.O)
public class SettingsFragment extends Fragment {

    private View view;
    private EditText userNameEditText;
    private Button logoutButton;
    private CheckBox checkBox;
    private UserSetting setting;
    private SettingsViewModel viewModel;
    private RealtimeDBController realtimeDBController;
    private boolean ignoreCheckBoxChange = false;
    private Context appContext;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_settings, container, false);
        bind();
        setListener();
        return view;
    }

    private void bind()
    {
        logoutButton = view.findViewById(R.id.fragment_settings_logoutButton);
        checkBox = view.findViewById(R.id.fragment_settings_useOnlineDatabaseCheckBox);
        userNameEditText = view.findViewById(R.id.fragment_settings_userNameEditText);
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        appContext = view.getContext().getApplicationContext();

        setting = viewModel.getUserSetting();
        realtimeDBController = RealtimeDBController.getController();

        checkBox.setChecked(setting.isUseOnlineDatabase());
        userNameEditText.setText(viewModel.getUserName());
    }

    private void setListener()
    {
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signOut();
            }
        });
        userNameEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.updateUserName(s.toString());
            }
        });
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (ignoreCheckBoxChange) {
                    return;
                }
                if (!isChecked) {
                    setting.setUseOnlineDatabase(false);
                    viewModel.updateUserSetting(setting);
                    return;
                }
                // User just enabled online sync: verify the Realtime Database first.
                realtimeDBController.checkDatabaseStatus(new RealtimeDBController.DatabaseStatusListener() {
                    @Override
                    public void onResult(boolean online) {
                        if (online) {
                            setting.setUseOnlineDatabase(true);
                            viewModel.updateUserSetting(setting);
                        } else {
                            setting.setUseOnlineDatabase(false);
                            viewModel.updateUserSetting(setting);
                            if (isAdded() && checkBox.isChecked()) {
                                ignoreCheckBoxChange = true;
                                checkBox.setChecked(false);
                                ignoreCheckBoxChange = false;
                            }
                            showOnlineDatabaseUnavailableToast();
                        }
                    }
                });
            }
        });
    }

    private void showOnlineDatabaseUnavailableToast() {
        // Use the application context so the toast still shows if the settings
        // screen was closed during the probe.
        Context context = appContext != null ? appContext : getContext();
        if (context == null) {
            return;
        }
        Toast.makeText(context, R.string.error_onlineDatabaseUnavailable, Toast.LENGTH_LONG).show();
    }

    private void signOut() {
        viewModel.initSystemModel();
        Context context = view.getContext();
        MyString.deleteStringInInternalStorage("AutoLogin");
        Intent intent = new Intent(context, LoginActivity.class);
        startActivity(intent);
        getActivity().finish();
    }
}