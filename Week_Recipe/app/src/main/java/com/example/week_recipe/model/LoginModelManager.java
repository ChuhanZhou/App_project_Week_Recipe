package com.example.week_recipe.model;


import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;

import com.example.week_recipe.dao.Repository;
import com.example.week_recipe.dao.realtimeDBS.RealtimeDBController;
import com.example.week_recipe.model.domain.user.Account;
import com.example.week_recipe.model.domain.user.AccountList;
import com.example.week_recipe.model.domain.user.UserData;
import com.example.week_recipe.model.domain.user.UserSetting;
import com.example.week_recipe.utility.MyString;

import java.util.concurrent.CountDownLatch;

@RequiresApi(api = Build.VERSION_CODES.O)
public class LoginModelManager implements LoginModel {
    private static LoginModelManager loginModelManager;
    private AccountList accountList;
    private Repository repository;

    private LoginModelManager(Context context)
    {
        repository = Repository.getInstance(context);
        accountList = new AccountList();
        // Load accounts synchronously so login()/register() never race with an
        // empty in-memory list.
        final CountDownLatch latch = new CountDownLatch(1);
        new Thread(()->{
            accountList = repository.getAllAccount();
            latch.countDown();
        }).start();
        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static LoginModelManager getLoginModelManager(Context context) {
        if (loginModelManager==null)
        {
            loginModelManager = new LoginModelManager(context);
        }
        return loginModelManager;
    }

    @Override
    public String login(String email, String password) {
        if (accountList.checkPassword(email, password))
        {
            loadUserData(email);
            MyString.saveStringToInternalStorage(email,"AutoLogin");
            return null;
        }
        return "Wrong account number or password!";
    }

    @Override
    public String register(String email, String password) {
        Account newAccount = new Account(email, password);
        String result =  accountList.addAccount(newAccount);
        if (result==null)
        {
            repository.insertAccount(newAccount);
            repository.insertUserData(new UserData(email,"User" + newAccount.hashCode()));
        }
        return result;
    }

    @Override
    public void addAccountInfo(String email,String password,String userName) {
        Account account = new Account(email, password);
        if (!accountList.hasAccount(email))
        {
            accountList.addAccount(account);
            repository.insertAccount(account);
            repository.insertUserData(new UserData(email,userName));
        }
        if (accountList.checkPassword(email, password))
        {
            loadUserData(email);
            MyString.saveStringToInternalStorage(email,"AutoLogin");
        }
    }

    @Override
    public void loginByGoogle(String email, String userName) {
        // Google Sign-In already verified the identity, so trust the e-mail and
        // create a local account on first sign-in. Auto-login also uses this
        // path (AutoLogin.txt is only written after a successful sign-in).
        if (!accountList.hasAccount(email))
        {
            Account account = new Account(email, "" + email.hashCode());
            if (accountList.addAccount(account) == null)
            {
                repository.insertAccount(account);
                String name = (userName == null || userName.isEmpty())
                        ? "User" + email.hashCode() : userName;
                repository.insertUserData(new UserData(email, name));
            }
        }
        loadUserData(email);
        MyString.saveStringToInternalStorage(email,"AutoLogin");
    }

    private void loadUserData(String email)
    {
        final CountDownLatch latch = new CountDownLatch(1);
        new Thread(()->{
            try {
                UserData data = repository.getUserDataByEmail(email);
                SystemModelManager.getSystemModelManager().setUserData(data);
            } finally {
                latch.countDown();
            }
        }).start();
        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        checkOnlineDatabase();
    }

    private void checkOnlineDatabase()
    {
        // Login-time probe: only expose online sync when the Realtime Database is
        // actually reachable; otherwise keep the setting off (local only).
        RealtimeDBController.getController().checkDatabaseStatus(online -> {
            UserData data = SystemModelManager.getSystemModelManager().getUserData();
            if (data == null) {
                return;
            }
            UserSetting setting = data.getSetting();
            if (setting == null) {
                setting = new UserSetting();
            }
            setting.setUseOnlineDatabase(online);
            // Route through the model so the Repository persists the setting and
            // updates the RealtimeDBController flag in one place.
            SystemModelManager.getSystemModelManager().updateUserSetting(setting);
        });
    }
}
