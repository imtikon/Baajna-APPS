package baajna.scroll.owner.mobioapp.utils;

import android.animation.ObjectAnimator;
import android.support.v7.widget.RecyclerView;

/**
 * Created by Jewel on 9/6/2015.
 */
public class AnimationUtils {
    private static int prePos;
   /* public static void animate(RecyclerView.ViewHolder holder,boolean goesDown){
        ObjectAnimator animator= ObjectAnimator.ofFloat(holder.itemView, "translationY", goesDown==true?100:-100, 0);
        animator.setDuration(1000);
        animator.start();

    }*/

    public static void animate(RecyclerView.ViewHolder holder,int pos){
        boolean goesDown=pos>prePos?true:false;
        prePos=pos;
        ObjectAnimator animator= ObjectAnimator.ofFloat(holder.itemView, "translationY", goesDown==true?100:-100, 0);
        animator.setDuration(1000);
        animator.start();

    }
    public static void gridAnimate(RecyclerView.ViewHolder holder){
        //ObjectAnimator animator= ObjectAnimator.ofFloat(holder.itemView, "scaleY", 0.5f, 1f);
        ObjectAnimator animator= ObjectAnimator.ofFloat(holder.itemView, "alpha", 0.0f, 1f);
        animator.setDuration(2000);
        animator.start();
    }
}
