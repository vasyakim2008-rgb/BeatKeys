// Adapted from AnySoftKeyboard GestureTypingDetector, Apache-2.0.
// https://github.com/AnySoftKeyboard/AnySoftKeyboard/blob/0bbd946aa0e7bc0036097476d7f777de4f64e520/ime/app/src/main/java/com/anysoftkeyboard/gesturetyping/GestureTypingDetector.java
// Modified for BeatKeys: standalone path scoring and dictionary ranking.
package com.beatkeys;
import java.util.*;
import android.graphics.PointF;
final class SwipeRanker {
 private static final double DIRECTION_PENALTY_FACTOR=1.0;
 static List<String> rank(List<PointF> points,Map<Character,PointF> keys,List<String> words,float unit){
  List<String> best=new ArrayList<>();List<Double> scores=new ArrayList<>();
  if(points.size()<2)return best;
  float[] actual=resample(points);
  for(String word:words){if(word.length()<2)continue;List<PointF> path=new ArrayList<>();boolean valid=true;
   for(char ch:word.toCharArray()){PointF p=keys.get(ch=='ё'?'е':ch);if(p==null){valid=false;break;}if(path.isEmpty()||path.get(path.size()-1)!=p)path.add(p);}
   if(!valid||path.size()<2)continue;
   PointF a=points.get(0),b=points.get(points.size()-1),c=path.get(0),d=path.get(path.size()-1);
   double ends=dist(a.x,a.y,c.x,c.y)+dist(b.x,b.y,d.x,d.y);
   if(ends>unit*4)continue;
   float[] target=resample(path);double score=0;for(int j=0;j<actual.length;j+=2)score+=dist(actual[j],actual[j+1],target[j],target[j+1])/unit;score=score/32+ends/unit*.65;
   int i=0;while(i<scores.size()&&scores.get(i)<=score)i++;
   if(i<3){scores.add(i,score);best.add(i,word);if(best.size()>3){best.remove(3);scores.remove(3);}}
  }return best;
 }
 static float[] resample(List<PointF> p){float[] out=new float[64];double[] lengths=new double[p.size()];for(int i=1;i<p.size();i++)lengths[i]=lengths[i-1]+dist(p.get(i-1).x,p.get(i-1).y,p.get(i).x,p.get(i).y);int j=1;for(int i=0;i<32;i++){double t=lengths[p.size()-1]*i/31;while(j<p.size()-1&&lengths[j]<t)j++;double d=lengths[j]-lengths[j-1];double a=d==0?0:(t-lengths[j-1])/d;PointF x=p.get(j-1),y=p.get(j);out[i*2]=(float)(x.x+(y.x-x.x)*a);out[i*2+1]=(float)(x.y+(y.y-x.y)*a);}return out;}
 static short[] corners(List<PointF> p,float unit){List<PointF> q=new ArrayList<>();q.add(p.get(0));for(int i=1;i<p.size()-1;i++){PointF a=q.get(q.size()-1),b=p.get(i),c=p.get(i+1);if(dist(a.x,a.y,b.x,b.y)<unit*.12)continue;if(calculateCosineOfAngleBetweenVectors(b.x-a.x,b.y-a.y,c.x-b.x,c.y-b.y)<.96)q.add(b);}q.add(p.get(p.size()-1));short[] out=new short[q.size()*2];for(int i=0;i<q.size();i++){out[2*i]=(short)(q.get(i).x/unit*100);out[2*i+1]=(short)(q.get(i).y/unit*100);}return out;}
  static double calculateDistanceBetweenUserPathAndWord(
      short[] actualUserPath, short[] generatedWordPath, double maxDistance) {
    // Debugging is still needed, but at least ASK won't crash this way
    if (actualUserPath.length < 2 || generatedWordPath.length == 0) {
      return Double.MAX_VALUE;
    }
    if (generatedWordPath.length > actualUserPath.length) return Double.MAX_VALUE;

    double cumulativeDistance = 0;
    int generatedWordCornerIndex = 0;

    // Track last gesture direction for use in second loop
    double lastGestureDirX = 0;
    double lastGestureDirY = 0;
    boolean hasLastGestureDirection = false;

    for (int userPathIndex = 0; userPathIndex < actualUserPath.length; userPathIndex += 2) {
      final int ux = actualUserPath[userPathIndex];
      final int uy = actualUserPath[userPathIndex + 1];
      int wx = generatedWordPath[generatedWordCornerIndex];
      int wy = generatedWordPath[generatedWordCornerIndex + 1];
      double distanceToGeneratedCorner = dist(ux, uy, wx, wy);

      if (generatedWordCornerIndex < generatedWordPath.length - 2) {
        // maybe this new point is closer to the next corner?
        // we only need to check one point ahead since the generated path little corners.
        short nextWx = generatedWordPath[generatedWordCornerIndex + 2];
        short nextWy = generatedWordPath[generatedWordCornerIndex + 3];
        final double distanceToNextGeneratedCorner = dist(ux, uy, nextWx, nextWy);
        if (distanceToNextGeneratedCorner < distanceToGeneratedCorner) {
          generatedWordCornerIndex += 2;
          distanceToGeneratedCorner = distanceToNextGeneratedCorner;
          wx = nextWx;
          wy = nextWy;
        }
      }

      // Calculate direction penalty if we have next points for both paths
      double directionPenaltyMultiplier = 1.0;

      // Check if previous gesture point exists
      // (userPathIndex >= 2 means we have a previous point)
      boolean hasPreviousGesturePoint = userPathIndex >= 2;
      // Check if previous generated point exists
      // (generatedWordCornerIndex >= 2 means we have a previous point)
      boolean hasPreviousGeneratedPoint = generatedWordCornerIndex >= 2;

      if (hasPreviousGesturePoint && hasPreviousGeneratedPoint) {
        // Calculate direction vectors
        double gestureDirX = ux - actualUserPath[userPathIndex - 2];
        double gestureDirY = uy - actualUserPath[userPathIndex - 1];
        double generatedDirX = wx - generatedWordPath[generatedWordCornerIndex - 2];
        double generatedDirY = wy - generatedWordPath[generatedWordCornerIndex - 1];

        directionPenaltyMultiplier =
            calculateDirectionPenaltyMultiplier(
                gestureDirX, gestureDirY, generatedDirX, generatedDirY);

        // Store last gesture direction for use in second loop
        lastGestureDirX = gestureDirX;
        lastGestureDirY = gestureDirY;
        hasLastGestureDirection = true;
      }

      cumulativeDistance += distanceToGeneratedCorner * directionPenaltyMultiplier;

      // Fail-fast: abort early if we've already exceeded the threshold
      if (cumulativeDistance > maxDistance) {
        return Double.MAX_VALUE;
      }
    }

    // we finished the user-path, but for this word there could still be additional
    // generated-path corners.
    // we'll need to add those too, with direction penalty using last known gesture direction.
    final int lastUx = actualUserPath[actualUserPath.length - 2];
    final int lastUy = actualUserPath[actualUserPath.length - 1];

    while (generatedWordCornerIndex < generatedWordPath.length) {
      short wx = generatedWordPath[generatedWordCornerIndex];
      short wy = generatedWordPath[generatedWordCornerIndex + 1];
      double distance = dist(lastUx, lastUy, wx, wy);

      // Apply direction penalty if we have last gesture direction and previous generated corner
      double directionPenaltyMultiplier = 1.0;

      // In this loop we always advance sequentially, so previous is generatedWordCornerIndex - 2
      boolean hasPreviousGeneratedCorner = generatedWordCornerIndex >= 2;

      if (hasLastGestureDirection && hasPreviousGeneratedCorner) {
        double generatedDirX = wx - generatedWordPath[generatedWordCornerIndex - 2];
        double generatedDirY = wy - generatedWordPath[generatedWordCornerIndex - 1];

        directionPenaltyMultiplier =
            calculateDirectionPenaltyMultiplier(
                lastGestureDirX, lastGestureDirY, generatedDirX, generatedDirY);
      }

      cumulativeDistance += distance * directionPenaltyMultiplier;

      // Fail-fast: abort early if we've already exceeded the threshold
      if (cumulativeDistance > maxDistance) {
        return Double.MAX_VALUE;
      }

      generatedWordCornerIndex += 2;
    }

    return cumulativeDistance;
  }

  /**
   * Calculates the direction penalty multiplier based on the angle between gesture and generated
   * word direction vectors. Same direction = 1.0 (no penalty), opposite = 3.0 (max penalty).
   */
  private static double calculateDirectionPenaltyMultiplier(
      double gestureDirX, double gestureDirY, double generatedDirX, double generatedDirY) {
    double cosAngle =
        calculateCosineOfAngleBetweenVectors(
            gestureDirX, gestureDirY, generatedDirX, generatedDirY);
    return 1.0 + DIRECTION_PENALTY_FACTOR * (1.0 - cosAngle);
  }

  /**
   * Calculates the cosine of the angle between two 2D vectors. Uses the dot product formula: cos(θ)
   * = (v1 · v2) / (|v1| * |v2|)
   *
   * @return cosine of angle between vectors, in range [-1, 1]. Returns 1.0 (no penalty) if either
   *     vector has zero length.
   */
  static double calculateCosineOfAngleBetweenVectors(
      double v1x, double v1y, double v2x, double v2y) {
    double magnitudeSquared1 = v1x * v1x + v1y * v1y;
    double magnitudeSquared2 = v2x * v2x + v2y * v2y;

    // If either vector has zero length, return 1.0 (no penalty)
    if (magnitudeSquared1 == 0 || magnitudeSquared2 == 0) {
      return 1.0;
    }

    double dotProduct = v1x * v2x + v1y * v2y;
    double magnitudeProduct = Math.sqrt(magnitudeSquared1 * magnitudeSquared2);

    // Clamp to [-1, 1] to handle floating point errors
    double cosine = dotProduct / magnitudeProduct;
    return Math.max(-1.0, Math.min(1.0, cosine));
  }

  private static double dist(double x1, double y1, double x2, double y2) {
    return Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
  }

}