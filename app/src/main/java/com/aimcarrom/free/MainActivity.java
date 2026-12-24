package com.aimcarrom.free;

import android.app.Activity;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import java.util.ArrayList;
import java.util.List;

/** Standalone demonstration. No login, subscription, network, or game integration. */
public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state){super.onCreate(state);setContentView(new Board());}
    final class Board extends View {
        final Paint paint=new Paint(3);
        float aimX=0,aimY=-1;
        Board(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);canvas.drawColor(Color.rgb(240,230,208));
            float w=getWidth(),h=getHeight(),side=Math.min(w,h)*0.88f,l=(w-side)/2,t=(h-side)/2,r=l+side,b=t+side;
            paint.setColor(Color.rgb(96,57,35));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(9);canvas.drawRect(l,t,r,b,paint);paint.setStyle(Paint.Style.FILL);
            List<Physics.Ball> balls=new ArrayList<>();
            Physics.Ball striker=new Physics.Ball(w/2,b-side*.12f,side*.026f);
            float norm=(float)Math.hypot(aimX,aimY);if(norm<.01f)norm=1;
            striker.vx=aimX/norm*side*2.2f;striker.vy=aimY/norm*side*2.2f;balls.add(striker);
            for(int i=0;i<9;i++){double a=i*Math.PI*2/9;balls.add(new Physics.Ball(w/2+(float)Math.cos(a)*side*.075f,t+side*.5f+(float)Math.sin(a)*side*.075f,side*.021f));}
            List<Physics.Segment> paths=Physics.predict(balls,l+8,t+8,r-8,b-8,250,0.012f);
            paint.setStrokeWidth(2.4f);paint.setStyle(Paint.Style.STROKE);
            for(Physics.Segment s:paths){paint.setColor(s.ballIndex==0?0xAA1976D2:0x779C27B0);canvas.drawLine(s.x1,s.y1,s.x2,s.y2,paint);}
            paint.setStyle(Paint.Style.FILL);
            for(int i=0;i<balls.size();i++){Physics.Ball ball=balls.get(i);paint.setColor(i==0?Color.BLUE:(i%2==0?Color.BLACK:Color.WHITE));canvas.drawCircle(ball.x,ball.y,ball.r,paint);}
            paint.setColor(Color.DKGRAY);paint.setTextSize(32);canvas.drawText("Drag to aim - simulation prototype",20,48,paint);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){
                aimX=e.getX()-getWidth()/2f;aimY=e.getY()-getHeight()*.85f;invalidate();return true;
            }
            return true;
        }
    }
}
