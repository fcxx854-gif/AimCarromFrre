package com.aimcarrom.free;

import java.util.ArrayList;
import java.util.List;

/** Deterministic 2D carrom prototype; units are pixels and seconds. */
public final class Physics {
    public static final class Ball {
        public float x,y,vx,vy,r;
        public Ball(float x,float y,float r){this.x=x;this.y=y;this.r=r;}
        public Ball copy(){ Ball b=new Ball(x,y,r);b.vx=vx;b.vy=vy;return b; }
    }
    public static final class Segment {
        public final float x1,y1,x2,y2;
        public final int ballIndex;
        Segment(float a,float b,float c,float d,int i){x1=a;y1=b;x2=c;y2=d;ballIndex=i;}
    }
    public static List<Segment> predict(List<Ball> input,float left,float top,float right,float bottom,int steps,float dt){
        List<Ball> balls=new ArrayList<>();
        for(Ball b:input) balls.add(b.copy());
        List<Segment> segments=new ArrayList<>();
        for(int t=0;t<steps;t++){
            for(int i=0;i<balls.size();i++){
                Ball b=balls.get(i);
                float px=b.x,py=b.y;
                b.x+=b.vx*dt;b.y+=b.vy*dt;
                if(b.x-b.r<left){b.x=left+b.r;b.vx=Math.abs(b.vx)*0.92f;}
                if(b.x+b.r>right){b.x=right-b.r;b.vx=-Math.abs(b.vx)*0.92f;}
                if(b.y-b.r<top){b.y=top+b.r;b.vy=Math.abs(b.vy)*0.92f;}
                if(b.y+b.r>bottom){b.y=bottom-b.r;b.vy=-Math.abs(b.vy)*0.92f;}
                float damping=(float)Math.exp(-1.35f*dt);
                b.vx*=damping;b.vy*=damping;
                if(b.vx*b.vx+b.vy*b.vy<2f){b.vx=0;b.vy=0;}
                if(px!=b.x||py!=b.y)segments.add(new Segment(px,py,b.x,b.y,i));
            }
            for(int i=0;i<balls.size();i++)for(int j=i+1;j<balls.size();j++){
                Ball a=balls.get(i),b=balls.get(j);
                float dx=b.x-a.x,dy=b.y-a.y,dist2=dx*dx+dy*dy,min=a.r+b.r;
                if(dist2>=min*min)continue;
                float dist=(float)Math.sqrt(Math.max(dist2,0.0001f)),nx=dx/dist,ny=dy/dist;
                float overlap=min-dist;
                a.x-=nx*overlap*0.5f;a.y-=ny*overlap*0.5f;
                b.x+=nx*overlap*0.5f;b.y+=ny*overlap*0.5f;
                float relative=(b.vx-a.vx)*nx+(b.vy-a.vy)*ny;
                if(relative<0){float impulse=-(1+0.94f)*relative*0.5f;
                    a.vx-=impulse*nx;a.vy-=impulse*ny;
                    b.vx+=impulse*nx;b.vy+=impulse*ny;
                }
            }
        }
        return segments;
    }
    private Physics(){}
}
