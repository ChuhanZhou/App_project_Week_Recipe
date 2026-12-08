package com.example.week_recipe.view.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.week_recipe.R;
import com.example.week_recipe.utility.CameraInterface;
import com.example.week_recipe.utility.MyPicture;
import com.example.week_recipe.utility.MyQRCode;
import com.example.week_recipe.view.myView.CameraSurfaceView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;

public class QRCodeScanFragment extends Fragment{
    private final static int HAS_NEW_DECODE_MESSAGE = 1101;
    private final static int NOT_FOUND_Q_R_CODE = 1102;
    private final static int IMAGE_FROM_PHOTO = 1001;
    private final static int PERMISSION_REQUEST_CAMERA = 1002;
    private View view;
    private CameraSurfaceView surfaceView;
    private TextView decodeTextView;
    private String decodeMessage;
    private Bitmap decodeBitmap;
    private Boolean needDecode;
    private FloatingActionButton chooseImageButton;
    private FloatingActionButton controlCameraButton;
    private FloatingActionButton controlFlashlightButton;
    private DecodeQRCodeListener listener;
    private boolean isOpen;

    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what)
            {
                case HAS_NEW_DECODE_MESSAGE:
                    decodeTextView.setText(decodeMessage);
                    break;
                case NOT_FOUND_Q_R_CODE:
                    Toast.makeText(getContext(), getString(R.string.error_qrCodeNotFound), Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_q_r_code_scan, container, false);
        init();
        bind();
        setListener();
        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        switch (requestCode)
        {
            case IMAGE_FROM_PHOTO:
                if (data!=null)
                {
                    Uri uri = data.getData();

                    new Thread(()->{
                    Bitmap read = MyPicture.getBitmapByUri(uri);
                    if (read!=null)
                    {
                        String info = MyQRCode.decodeQRCode(read);
                        if (info==null)
                        {
                            read = MyPicture.getBinarizationBitmapBaseOnOriginalBitmap(read,true);
                            info = MyQRCode.decodeQRCode(read);
                        }
                        if(info!=null)
                        {
                            updateDecodeMessage(info,read);
                        }
                        else
                        {
                            Message message = new Message();
                            message.what = NOT_FOUND_Q_R_CODE;
                            handler.sendMessage(message);
                        }
                    }
                    }).start();
                }
                break;
        }
    }

    @Override
    public void onPause() {
        needDecode = false;
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isOpen)
        {
            openCamera(listener);
        }
    }

    private void init()
    {
        needDecode = false;
    }

    public void bind()
    {
        surfaceView = view.findViewById(R.id.fragment_QRCodeScan_surfaceView);
        decodeTextView = view.findViewById(R.id.fragment_QRCodeScan_decodeTextView);
        chooseImageButton = view.findViewById(R.id.fragment_QRCodeScan_chooseImageButton);
        controlCameraButton = view.findViewById(R.id.fragment_QRCodeScan_controlCameraButton);
        controlFlashlightButton = view.findViewById(R.id.fragment_QRCodeScan_controlFlashlightButton);
        updateControlFlashlightButtonStatus();
    }

    private void setListener()
    {
        chooseImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageFromLocal();
            }
        });
        controlCameraButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickControlCameraButton();
            }
        });
        controlFlashlightButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickControlFlashlightButton();
                updateControlFlashlightButtonStatus();
            }
        });
    }

    private void updateDecodeMessage(String newMessage,Bitmap bitmap)
    {
        decodeMessage = newMessage;
        decodeBitmap = bitmap;
        if (listener!=null)
        {
            listener.onDecodeNewInfo(newMessage);
        }
        Message message = new Message();
        message.what = HAS_NEW_DECODE_MESSAGE;
        handler.sendMessage(message);
    }

    private Boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                // The listener was stored by openCamera() before it asked for the
                // permission, so handing the field back in resumes the pending scan.
                openCamera(listener);

            } else {
                if (isAdded()) {
                    Toast.makeText(requireContext(),
                            getString(R.string.msg_requireCameraPermission),
                            Toast.LENGTH_LONG).show();
                }
                // Keep the toggle reachable so the user can retry once the
                // permission is granted from the system settings.
                if (controlCameraButton != null) {
                    controlCameraButton.setVisibility(View.VISIBLE);
                }
            }
        }
    }


    public void openCamera(DecodeQRCodeListener listener)
    {
        // Remember the listener before anything can return early: when the camera
        // permission is still missing this method returns, and the granted callback
        // re-enters it through onRequestPermissionsResult(). Assigning the field only
        // after the permission check left it null on the first run, so the camera
        // opened without a listener: decoded codes were never forwarded to the caller
        // (the screen did not navigate back) and the toggle button was never hidden.
        this.listener = listener;
        decodeMessage = null;
        decodeTextView.setText(null);

        if (!hasCameraPermission()) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    PERMISSION_REQUEST_CAMERA
            );

            return;
        }

        if (listener!=null)
        {
            controlCameraButton.setVisibility(View.GONE);
        }

        if (checkCamera())
        {
            if (needDecode)
            {
                stopCamera();
            }

            surfaceView.openCamera();
            needDecode = true;
            new Thread(()->{
                while (needDecode)
                {
                    Bitmap preview = surfaceView.getPreview();

                    if (preview!=null)
                    {
                        String message = MyQRCode.decodeQRCode(preview);
                        if (message==null)
                        {
                            preview = MyPicture.getBinarizationBitmapBaseOnOriginalBitmap(preview,true);
                            message = MyQRCode.decodeQRCode(preview);
                        }
                        if(message!=null)
                        {
                            updateDecodeMessage(message,preview);
                        }
                    }
                    else
                    {
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }).start();
            isOpen = true;
            Toast.makeText(getContext(), getString(R.string.msg_cameraOn), Toast.LENGTH_SHORT).show();
        }
        updateControlCameraButtonStatus();
    }

    public Bitmap getDecodeBitmap() {
        return decodeBitmap;
    }

    public String getDecodeMessage() {
        return decodeMessage;
    }

    public void setListener(DecodeQRCodeListener listener) {
        this.listener = listener;
    }

    public void stopCamera()
    {
        surfaceView.stopCamera();
        needDecode = false;
        // decodeMessage = null;
        decodeBitmap = null;
        //decodeTextView.setText(null);
        isOpen = false;
        updateControlCameraButtonStatus();
        updateControlFlashlightButtonStatus();
    }

    private boolean checkCamera()
    {
        if (surfaceView.checkCamera()) {
            return true;
        } else {
            Toast.makeText(getContext(), getString(R.string.error_cameraNotFound), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void clickControlCameraButton()
    {
        if (isOpen)
        {
            stopCamera();
        }
        else
        {
            openCamera(listener);
        }
    }

    private void updateControlCameraButtonStatus()
    {
        if (isOpen)
        {
            @SuppressLint("ResourceType") ColorStateList colorStateList = ContextCompat.getColorStateList(getContext(), R.color.button_background1);
            controlCameraButton.setBackgroundTintMode(PorterDuff.Mode.SRC_ATOP);
            controlCameraButton.setBackgroundTintList(colorStateList);
        }
        else
        {
            @SuppressLint("ResourceType") ColorStateList colorStateList = ContextCompat.getColorStateList(getContext(), R.color.button_background2);
            controlCameraButton.setBackgroundTintMode(PorterDuff.Mode.SRC_ATOP);
            controlCameraButton.setBackgroundTintList(colorStateList);
        }
    }

    private void clickControlFlashlightButton()
    {
        if (!surfaceView.isOpen())
        {
            Toast.makeText(getContext(), getString(R.string.msg_requireCameraOn), Toast.LENGTH_SHORT).show();
        }
        else
        {
            if (CameraInterface.getInstance().isFlashLightIsOpen())
            {
                CameraInterface.getInstance().closeFlashLight();
            }
            else
            {
                CameraInterface.getInstance().openFlashLight();
            }
        }
    }

    private void updateControlFlashlightButtonStatus()
    {
        if (CameraInterface.getInstance().isFlashLightIsOpen())
        {
            @SuppressLint("ResourceType") ColorStateList colorStateList = ContextCompat.getColorStateList(getContext(), R.color.button_background1);
            controlFlashlightButton.setBackgroundTintMode(PorterDuff.Mode.SRC_ATOP);
            controlFlashlightButton.setBackgroundTintList(colorStateList);
        }
        else
        {
            @SuppressLint("ResourceType") ColorStateList colorStateList = ContextCompat.getColorStateList(getContext(), R.color.button_background2);
            controlFlashlightButton.setBackgroundTintMode(PorterDuff.Mode.SRC_ATOP);
            controlFlashlightButton.setBackgroundTintList(colorStateList);
        }
    }

    private void selectImageFromLocal() {
        Intent intent;
        if (Build.VERSION.SDK_INT < 19)
        {
            intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
        }
        else
        {
            intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        }
        startActivityForResult(intent,IMAGE_FROM_PHOTO);
    }

    public interface DecodeQRCodeListener
    {
        void onDecodeNewInfo(String info);
    }
}