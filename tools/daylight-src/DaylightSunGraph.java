package com.miui.weather2.view.onOnePage;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import com.miui.weather2.structures.TodayData;
import com.miui.weather2.tools.x0;
import com.miui.weather2.tools.z0;
import java.util.Date;
import java.util.Locale;

/**
 * Keeps Xiaomi's original sunrise/sunset graph and adds the calculated
 * daylight duration using the same city-local sunrise and sunset values.
 */
public final class DaylightSunGraph extends RealTimeSunGraph {
    private final Paint daylightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String daylightLabel = "";
    private int lightMode;

    public DaylightSunGraph(Context context, AttributeSet attrs) {
        super(context, attrs);
        daylightPaint.setTextAlign(Paint.Align.CENTER);
        daylightPaint.setTypeface(android.graphics.Typeface.create(
                "sans-serif-medium", android.graphics.Typeface.NORMAL));
        daylightPaint.setTextSize(10.0f * getResources().getDisplayMetrics().density);
    }

    @Override
    public void f(TodayData todayData, int mode) {
        super.f(todayData, mode);
        lightMode = mode;
        daylightLabel = "";
        if (todayData == null) {
            invalidate();
            return;
        }

        Date sunrise = x0.B(getContext(), todayData.getSunRiseTodayLocal());
        Date sunset = x0.B(getContext(), todayData.getSunSetTodayLocal());
        if (sunrise == null || sunset == null) {
            invalidate();
            return;
        }

        long minutes = (sunset.getTime() - sunrise.getTime()) / 60000L;
        if (minutes <= 0L || minutes >= 1440L) {
            invalidate();
            return;
        }

        long hours = minutes / 60L;
        long remainder = minutes % 60L;
        daylightLabel = String.format(Locale.getDefault(),
                "Световой день: %d ч %02d мин", hours, remainder);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (daylightLabel.isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        boolean lightText = z0.A0(lightMode);
        daylightPaint.setColor(lightText ? Color.WHITE : Color.rgb(55, 58, 68));
        daylightPaint.setShadowLayer(1.5f * density, 0.0f, 1.0f * density,
                lightText ? 0x99000000 : 0x66FFFFFF);
        canvas.drawText(daylightLabel, getWidth() / 2.0f,
                getHeight() - 3.0f * density, daylightPaint);
    }
}
