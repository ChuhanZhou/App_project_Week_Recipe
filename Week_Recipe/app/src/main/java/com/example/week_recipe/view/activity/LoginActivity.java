package com.example.week_recipe.view.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.example.week_recipe.R;
import com.example.week_recipe.model.LoginModel;
import com.example.week_recipe.model.LoginModelManager;
import com.example.week_recipe.utility.MyPicture;
import com.example.week_recipe.utility.MyString;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;


public class LoginActivity extends AppCompatActivity {

    private static final int RC_GOOGLE_SIGN_IN = 9001;

    private LoginModel loginModel;
    private GoogleSignInClient googleSignInClient;

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button registerButton;
    private Button googleButton;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init();
        setContentView(R.layout.activity_login);
        bind();
        setListener();
        checkAutoLogin();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void init()
    {
        MyPicture.setContext(getApplicationContext());
        MyString.setContext(getApplicationContext());
        loginModel = LoginModelManager.getLoginModelManager(getApplicationContext());

        // Google Sign-In verifies the Google account (the job FirebaseUI used to
        // do). It needs a live OAuth Android client whose package name + signing
        // SHA-1 match this app; it does not need a client id in the code.
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void bind()
    {
        emailEditText = findViewById(R.id.login_emailEditText);
        passwordEditText = findViewById(R.id.login_passwordEditText);
        loginButton = findViewById(R.id.login_loginButton);
        registerButton = findViewById(R.id.login_registerButton);
        googleButton = findViewById(R.id.login_googleButton);
    }

    private void setListener()
    {
        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString();
            if (MyString.isNullOrEmptyOrFullOfSpace(email))
            {
                Toast.makeText(this, "Please input your email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (MyString.isNullOrEmpty(password))
            {
                Toast.makeText(this, "Please input your password", Toast.LENGTH_SHORT).show();
                return;
            }
            String result = loginModel.login(email, password);
            if (result == null)
            {
                goHome(email);
            }
            else
            {
                Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            }
        });

        registerButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString();
            if (MyString.isNullOrEmptyOrFullOfSpace(email))
            {
                Toast.makeText(this, "Please input your email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (MyString.isNullOrEmpty(password))
            {
                Toast.makeText(this, "Please input your password", Toast.LENGTH_SHORT).show();
                return;
            }
            String result = loginModel.register(email, password);
            if (result == null)
            {
                loginModel.addAccountInfo(email, password, "User" + email.hashCode());
                goHome(email);
            }
            else
            {
                Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            }
        });

        googleButton.setOnClickListener(v -> {
            startActivityForResult(googleSignInClient.getSignInIntent(), RC_GOOGLE_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_GOOGLE_SIGN_IN)
        {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleGoogleSignInResult(task);
        }
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> task)
    {
        try
        {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            String email = account.getEmail();
            if (MyString.isNullOrEmptyOrFullOfSpace(email))
            {
                Toast.makeText(this, "Google account has no e-mail address", Toast.LENGTH_LONG).show();
                return;
            }
            // The e-mail is already verified by Google, so log in the local Room
            // account directly (creating one on first sign-in).
            loginModel.loginByGoogle(email, account.getDisplayName());
            goHome(email);
        }
        catch (ApiException e)
        {
            Toast.makeText(this, "Google sign-in failed (code " + e.getStatusCode() + ")", Toast.LENGTH_LONG).show();
        }
    }

    private void checkAutoLogin()
    {
        String email = MyString.readStringFromInternalStorage("AutoLogin");
        if (email != null)
        {
            loginModel.loginByGoogle(email, null);
            goHome(email);
        }
    }

    private void goHome(String email)
    {
        Intent intent = new Intent(getApplicationContext(), HomePageActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}
