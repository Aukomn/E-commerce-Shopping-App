package cn.walmart.app.wemutil;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

//摇一摇
public class ShakeHelper implements SensorEventListener {

    //传感器
    private final SensorManager mSensorManager;

    //回调
    private ShakeHandler mShakeHandler;

    //已经监听到了
    private boolean mShake;

    public ShakeHelper(Context context) {

        mSensorManager = (SensorManager)context.getSystemService(Context.SENSOR_SERVICE);
    }

    public void setShakeHandler(ShakeHandler shakeHandler) {
        mShakeHandler = shakeHandler;
    }

    //开始监听
    public void start(){
        mShake = false;
        mSensorManager.registerListener(this, mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_NORMAL);
    }

    //停止监听
    public void stop(){
        mSensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        int type = event.sensor.getType();

        if (type == Sensor.TYPE_ACCELEROMETER) {

            //获取三个方向值
            float[] values = event.values;
            float x = values[0];
            float y = values[1];
            float z = values[2];
//            Log.d("", "sar = " + Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2)));

            if (Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2)) > 25 && !mShake) {
                mShake = true;
                if(mShakeHandler != null){
                    mShakeHandler.onShake();
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    //摇一摇回调
    public interface ShakeHandler{

        //开始摇一摇
        void onShake();
    }
}
