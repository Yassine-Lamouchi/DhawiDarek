package tn.dhawidarek.app.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.engine.SimulationResult;

/**
 * Courbe de l'évolution de la réserve d'énergie au fil des jours simulés.
 * <p>
 * Rendu 100 % natif (aucune dépendance graphique externe) : dégradé sous la
 * courbe, points et repère de la capacité de départ.
 */
public class ReserveChartView extends View {

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF areaRect = new RectF();

    private final List<Float> values = new ArrayList<>();
    private float maxValue = 1f;
    private int greenColor;
    private int amberColor;
    private int redColor;
    private int textColor;

    public ReserveChartView(Context context) {
        super(context);
        init(context);
    }

    public ReserveChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ReserveChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        greenColor = ContextCompat.getColor(context, R.color.dd_green);
        amberColor = ContextCompat.getColor(context, R.color.dd_amber);
        redColor = ContextCompat.getColor(context, R.color.dd_red);
        textColor = ContextCompat.getColor(context, R.color.dd_text_secondary);

        float density = getResources().getDisplayMetrics().density;
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(2.5f * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        dotPaint.setStyle(Paint.Style.FILL);
        dotInnerPaint.setStyle(Paint.Style.FILL);
        dotInnerPaint.setColor(Color.WHITE);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f * density);
        gridPaint.setColor(ContextCompat.getColor(context, R.color.dd_outline));
        gridPaint.setAlpha(90);

        textPaint.setColor(textColor);
        textPaint.setTextSize(10f * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    /** Alimente la vue avec la chronologie issue du moteur de calcul. */
    public void setTimeline(List<SimulationResult.DayPoint> timeline, double initialCapacityWh) {
        values.clear();
        float max = (float) Math.max(initialCapacityWh, 1);
        for (SimulationResult.DayPoint point : timeline) {
            values.add((float) point.getRemainingWh());
            max = Math.max(max, (float) point.getRemainingWh());
        }
        maxValue = max;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float padLeft = 10f * density;
        float padRight = 10f * density;
        float padTop = 14f * density;
        float padBottom = 26f * density;

        areaRect.set(padLeft, padTop, getWidth() - padRight, getHeight() - padBottom);
        float stepX = values.size() > 1 ? areaRect.width() / (values.size() - 1) : areaRect.width();

        // Grille horizontale
        for (int i = 0; i <= 3; i++) {
            float y = areaRect.top + areaRect.height() * i / 3f;
            canvas.drawLine(areaRect.left, y, areaRect.right, y, gridPaint);
        }

        // Points de la courbe
        float[] xs = new float[values.size()];
        float[] ys = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            xs[i] = areaRect.left + stepX * i;
            float ratio = maxValue > 0 ? values.get(i) / maxValue : 0f;
            ys[i] = areaRect.bottom - areaRect.height() * ratio;
        }

        // Zone dégradée sous la courbe
        Path area = new Path();
        area.moveTo(xs[0], areaRect.bottom);
        for (int i = 0; i < xs.length; i++) {
            area.lineTo(xs[i], ys[i]);
        }
        area.lineTo(xs[xs.length - 1], areaRect.bottom);
        area.close();

        fillPaint.setShader(new LinearGradient(0, areaRect.top, 0, areaRect.bottom,
                withAlpha(greenColor, 90), withAlpha(greenColor, 4), Shader.TileMode.CLAMP));
        canvas.drawPath(area, fillPaint);

        // Ligne
        Path line = new Path();
        line.moveTo(xs[0], ys[0]);
        for (int i = 1; i < xs.length; i++) {
            line.lineTo(xs[i], ys[i]);
        }
        linePaint.setColor(greenColor);
        canvas.drawPath(line, linePaint);

        // Points + étiquettes
        for (int i = 0; i < xs.length; i++) {
            int color = colorForRatio(maxValue > 0 ? values.get(i) / maxValue : 0f);
            dotPaint.setColor(withAlpha(color, 70));
            canvas.drawCircle(xs[i], ys[i], 7f * density, dotPaint);
            dotPaint.setColor(color);
            canvas.drawCircle(xs[i], ys[i], 4f * density, dotPaint);
            dotInnerPaint.setShader(null);
            dotInnerPaint.setColor(ContextCompat.getColor(getContext(), R.color.dd_surface));
            canvas.drawCircle(xs[i], ys[i], 1.7f * density, dotInnerPaint);

            canvas.drawText("J" + (i + 1), xs[i], areaRect.bottom + 16f * density, textPaint);
        }
    }

    private int colorForRatio(float ratio) {
        if (ratio > 0.55f) {
            return greenColor;
        }
        if (ratio > 0.25f) {
            return amberColor;
        }
        return redColor;
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
