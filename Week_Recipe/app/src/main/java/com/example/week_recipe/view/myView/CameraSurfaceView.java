package com.example.week_recipe.view.myView;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.Camera;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.week_recipe.utility.CameraInterface;

public class CameraSurfaceView extends SurfaceView implements SurfaceHolder.Callback, CameraInterface.CameraOpenOverCallback {

    private Context context;
    private SurfaceHolder surfaceHolder;
    private boolean isOpen;
    private int windowWidth = -1;
    private int windowHeight = -1;

    public CameraSurfaceView(Context context) {
        super(context);
        init();
    }

    public CameraSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CameraSurfaceView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        surfaceHolder = holder;
        if (windowWidth ==-1&& windowHeight ==-1)
        {
            windowWidth = getWidth();
            windowHeight = getHeight();
        }
        if (isOpen)
        {
            CameraInterface.getInstance().startPreview(surfaceHolder,getWidth(),getHeight(),true);
        }
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        surfaceHolder = holder;
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        CameraInterface.getInstance().stopCamera();
    }

    private void init() {
        context = getContext();
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
    }

    public SurfaceHolder getSurfaceHolder() {
        return surfaceHolder;
    }

    public void openCamera()
    {
        CameraInterface.getInstance().openCamera(this);
    }

    public void stopCamera(){
        CameraInterface.getInstance().stopCamera();
        isOpen = false;
    }

    public boolean checkCamera()
    {
        if (context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            return true;
        } else {
            return false;
        }
    }

    public Bitmap getPreview() {
        return CameraInterface.getInstance().getPreview();
    }

    public boolean isOpen() {
        return isOpen;
    }

    @Override
    public void cameraHasOpened() {
        isOpen = true;
        CameraInterface.getInstance().startPreview(surfaceHolder, windowWidth, windowHeight,true);

        Camera.Size size = CameraInterface.getInstance().getPreviewSize();
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        float previewRatio = (float) size.width / size.height;
        layoutParams.width = windowWidth;
        layoutParams.height = (int) (windowWidth *previewRatio);
        setLayoutParams(layoutParams);
    }
}
