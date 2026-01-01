package hms.spm.util;

import net.sf.jasperreports.engine.JRChart;
import net.sf.jasperreports.engine.JRChartCustomizer;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.renderer.category.BarRenderer;

import java.awt.*;

/**
 * Created by yasitha on 7/4/16.
 */
public class BarChartCustomizer implements JRChartCustomizer {
    public void customize(JFreeChart chart, JRChart jasperChart) {
        BarRenderer renderer = (BarRenderer) chart.getCategoryPlot().getRenderer();

        for (int i = 0; i < chart.getCategoryPlot().getCategories().size(); i++) {
            renderer.setSeriesPaint(i, Color.GRAY);
        }
    }
}
