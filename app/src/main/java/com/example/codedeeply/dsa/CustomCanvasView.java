package com.example.codedeeply.dsa;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.*;

public class CustomCanvasView extends View {

    public interface VisualizerCallback {
        void onElementClicked(int index);
    }

    private int[] arrayData = {10, 20, 30, 40, 50};
    private Map<Integer, Integer> highlights = new HashMap<>();
    private Map<Integer, String> elementLabels = new HashMap<>();
    private String dataType = "Array";
    private VisualizerCallback callback;

    // For linked list/tree/graph specific data
    private List<int[]> connections = new ArrayList<>(); // [from, to] pairs
    private Map<Integer, String> nodeLabels = new HashMap<>();

    // Paint objects
    private Paint elementPaint;
    private Paint textPaint;
    private Paint highlightPaint;
    private Paint pointerPaint;
    private Paint linePaint;
    private Paint labelPaint;

    // Dimensions
    private int elementWidth;
    private int elementHeight;
    private int padding = 20;
    private int textSize = 24;

    // For linked list/tree/graph
    private int nodeRadius = 40;
    private int nodeSpacing = 100;
    private Map<Integer, Point> nodePositions = new HashMap<>();

    public CustomCanvasView(Context context) {
        super(context);
        init();
    }

    public CustomCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CustomCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Element paint (default blue)
        elementPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        elementPaint.setColor(Color.parseColor("#2196F3"));
        elementPaint.setStyle(Paint.Style.FILL);

        // Highlight paint
        highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setStyle(Paint.Style.FILL);

        // Text paint
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(textSize);
        textPaint.setTextAlign(Paint.Align.CENTER);

        // Pointer paint (for linked list)
        pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointerPaint.setColor(Color.BLACK);
        pointerPaint.setStrokeWidth(4);

        // Line paint (for connections)
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(Color.GRAY);
        linePaint.setStrokeWidth(3);

        // Label paint
        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.BLACK);
        labelPaint.setTextSize(16);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setArrayData(int[] data) {
        this.arrayData = data;
        calculateDimensions();
        invalidate();
    }

    public void setHighlights(Map<Integer, Integer> highlights) {
        this.highlights = highlights != null ? highlights : new HashMap<>();
        invalidate();
    }

    public void setElementLabels(Map<Integer, String> labels) {
        this.elementLabels = labels != null ? labels : new HashMap<>();
        invalidate();
    }

    public void setConnections(List<int[]> connections) {
        this.connections = connections != null ? connections : new ArrayList<>();
        invalidate();
    }

    public void setNodeLabels(Map<Integer, String> labels) {
        this.nodeLabels = labels != null ? labels : new HashMap<>();
        invalidate();
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
        calculateDimensions();
        invalidate();
    }

    public void setVisualizerCallback(VisualizerCallback callback) {
        this.callback = callback;
    }

    private void calculateDimensions() {
        int width = getWidth();
        if (width == 0) return;

        switch (dataType) {
            case "Array":
                elementWidth = Math.min(80, (width - padding * 2) / arrayData.length - padding);
                elementHeight = elementWidth * 2;
                break;
            case "Linked List":
            case "Binary Tree":
            case "Graph":
                calculateNodePositions();
                break;
            case "Stack":
                elementWidth = 80;
                elementHeight = 50;
                break;
            case "Queue":
                elementWidth = 80;
                elementHeight = 60;
                break;
        }
    }

    private void calculateNodePositions() {
        nodePositions.clear();
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        switch (dataType) {
            case "Linked List":
                for (int i = 0; i < arrayData.length; i++) {
                    int x = padding + i * (nodeRadius * 2 + nodeSpacing);
                    int y = centerY;
                    nodePositions.put(i, new Point(x, y));
                }
                break;

            case "Binary Tree":
                // Calculate positions for binary tree
                if (arrayData.length > 0) {
                    int treeHeight = getTreeHeight();
                    int levelHeight = (getHeight() - padding * 2) / (treeHeight + 1);

                    for (int i = 0; i < arrayData.length; i++) {
                        int level = getTreeLevel(i);
                        int nodesInLevel = (int) Math.pow(2, level);
                        int indexInLevel = i - ((int) Math.pow(2, level) - 1);

                        float ratio = (float)(indexInLevel + 0.5) / nodesInLevel;
                        int x = padding + (int)((getWidth() - 2 * padding) * ratio);
                        int y = padding + level * levelHeight;
                        nodePositions.put(i, new Point(x, y));
                    }
                }
                break;

            case "Graph":
                // Circular layout for graph
                double angleStep = 2 * Math.PI / Math.max(1, arrayData.length);
                int radius = Math.min(getWidth(), getHeight()) / 3;

                for (int i = 0; i < arrayData.length; i++) {
                    double angle = i * angleStep;
                    int x = centerX + (int) (radius * Math.cos(angle));
                    int y = centerY + (int) (radius * Math.sin(angle));
                    nodePositions.put(i, new Point(x, y));
                }
                break;
        }
    }

    private int getTreeHeight() {
        if (arrayData.length == 0) return 0;
        return (int) (Math.log(arrayData.length) / Math.log(2)) + 1;
    }

    private int getTreeLevel(int index) {
        if (index == 0) return 0;
        return (int) (Math.log(index + 1) / Math.log(2));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        calculateDimensions();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Clear canvas
        canvas.drawColor(Color.TRANSPARENT);

        // Draw based on data type
        switch (dataType) {
            case "Array":
                drawArray(canvas);
                break;
            case "Linked List":
                drawLinkedList(canvas);
                break;
            case "Binary Tree":
                drawBinaryTree(canvas);
                break;
            case "Graph":
                drawGraph(canvas);
                break;
            case "Stack":
                drawStack(canvas);
                break;
            case "Queue":
                drawQueue(canvas);
                break;
        }
    }

    private void drawArray(Canvas canvas) {
        int startX = padding;
        int startY = getHeight() / 2 - elementHeight / 2;

        for (int i = 0; i < arrayData.length; i++) {
            int x = startX + i * (elementWidth + padding);
            int y = startY;

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw element
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);

            RectF rect = new RectF(x, y, x + elementWidth, y + elementHeight);
            canvas.drawRoundRect(rect, 10, 10, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]),
                x + elementWidth / 2,
                y + elementHeight / 2 + textSize / 3,
                textPaint);

            // Draw label if exists
            if (elementLabels.containsKey(i)) {
                labelPaint.setColor(Color.BLACK);
                canvas.drawText(elementLabels.get(i),
                    x + elementWidth / 2,
                    y - 10,
                    labelPaint);
            }

            // Draw index
            labelPaint.setColor(Color.BLACK);
            canvas.drawText("Index " + i,
                x + elementWidth / 2,
                y + elementHeight + textSize + 5,
                labelPaint);

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawRoundRect(rect, 10, 10, paint);
        }
    }

    private void drawLinkedList(Canvas canvas) {
        // Draw connections
        for (int[] connection : connections) {
            if (connection.length >= 2) {
                Point from = nodePositions.get(connection[0]);
                Point to = nodePositions.get(connection[1]);

                if (from != null && to != null) {
                    // Draw line
                    canvas.drawLine(
                        from.x + nodeRadius, from.y,
                        to.x - nodeRadius, to.y,
                        linePaint);

                    // Draw arrow
                    drawArrow(canvas,
                        from.x + nodeRadius, from.y,
                        to.x - nodeRadius, to.y);
                }
            }
        }

        // Draw nodes
        for (int i = 0; i < arrayData.length; i++) {
            Point pos = nodePositions.get(i);
            if (pos == null) continue;

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw node
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]), pos.x, pos.y + textSize / 3, textPaint);

            // Draw node label
            if (nodeLabels.containsKey(i)) {
                labelPaint.setColor(Color.BLACK);
                canvas.drawText(nodeLabels.get(i),
                    pos.x, pos.y - nodeRadius - 10, labelPaint);
            }

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);
        }
    }

    private void drawBinaryTree(Canvas canvas) {
        // Draw connections
        for (int[] connection : connections) {
            if (connection.length >= 2) {
                Point parent = nodePositions.get(connection[0]);
                Point child = nodePositions.get(connection[1]);

                if (parent != null && child != null) {
                    // Calculate angle for line
                    float angle = (float) Math.atan2(child.y - parent.y, child.x - parent.x);
                    float startX = parent.x + nodeRadius * (float) Math.cos(angle);
                    float startY = parent.y + nodeRadius * (float) Math.sin(angle);
                    float endX = child.x - nodeRadius * (float) Math.cos(angle);
                    float endY = child.y - nodeRadius * (float) Math.sin(angle);

                    canvas.drawLine(startX, startY, endX, endY, linePaint);
                }
            }
        }

        // Draw nodes
        for (int i = 0; i < arrayData.length; i++) {
            Point pos = nodePositions.get(i);
            if (pos == null) continue;

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw node
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]), pos.x, pos.y + textSize / 3, textPaint);

            // Draw node label
            if (nodeLabels.containsKey(i)) {
                labelPaint.setColor(Color.BLACK);
                canvas.drawText(nodeLabels.get(i),
                    pos.x, pos.y - nodeRadius - 10, labelPaint);
            }

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);
        }
    }

    private void drawGraph(Canvas canvas) {
        // Draw edges from connections
        for (int[] connection : connections) {
            if (connection.length >= 2) {
                Point p1 = nodePositions.get(connection[0]);
                Point p2 = nodePositions.get(connection[1]);

                if (p1 != null && p2 != null) {
                    canvas.drawLine(p1.x, p1.y, p2.x, p2.y, linePaint);
                    // Draw weight if connection has weight
                    if (connection.length >= 3) {
                        int midX = (p1.x + p2.x) / 2;
                        int midY = (p1.y + p2.y) / 2;
                        labelPaint.setColor(Color.RED);
                        canvas.drawText(String.valueOf(connection[2]),
                            midX, midY - 10, labelPaint);
                    }
                }
            }
        }

        // Draw nodes
        for (int i = 0; i < arrayData.length; i++) {
            Point pos = nodePositions.get(i);
            if (pos == null) continue;

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw node
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]), pos.x, pos.y + textSize / 3, textPaint);

            // Draw vertex label
            labelPaint.setColor(Color.BLACK);
            canvas.drawText("V" + i, pos.x, pos.y - nodeRadius - 10, labelPaint);

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(pos.x, pos.y, nodeRadius, paint);
        }
    }

    private void drawStack(Canvas canvas) {
        int centerX = getWidth() / 2;
        int startY = getHeight() - padding - elementHeight;

        for (int i = arrayData.length - 1; i >= 0; i--) {
            int y = startY - (arrayData.length - 1 - i) * (elementHeight + 5);

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw element
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);

            RectF rect = new RectF(centerX - elementWidth / 2, y,
                centerX + elementWidth / 2, y + elementHeight);
            canvas.drawRoundRect(rect, 10, 10, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]),
                centerX,
                y + elementHeight / 2 + textSize / 3,
                textPaint);

            // Draw label if exists
            if (elementLabels.containsKey(i)) {
                labelPaint.setColor(Color.BLACK);
                canvas.drawText(elementLabels.get(i),
                    centerX,
                    y - 10,
                    labelPaint);
            }

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawRoundRect(rect, 10, 10, paint);

            // Draw stack indicator
            if (i == arrayData.length - 1) {
                labelPaint.setColor(Color.RED);
                canvas.drawText("TOP", centerX, y - 20, labelPaint);
            }
        }

        // Draw stack base
        canvas.drawRect(centerX - elementWidth / 2 - 10, startY + elementHeight + 5,
            centerX + elementWidth / 2 + 10, startY + elementHeight + 15, elementPaint);
    }

    private void drawQueue(Canvas canvas) {
        int startY = getHeight() / 2 - elementHeight / 2;
        int elementSpacing = elementWidth + 20;
        int totalWidth = arrayData.length * elementSpacing;
        int startX = (getWidth() - totalWidth) / 2;

        for (int i = 0; i < arrayData.length; i++) {
            int x = startX + i * elementSpacing;

            // Determine color
            int color = highlights.containsKey(i) ? highlights.get(i) : elementPaint.getColor();

            // Draw element
            Paint paint = new Paint(elementPaint);
            paint.setColor(color);

            RectF rect = new RectF(x, startY, x + elementWidth, startY + elementHeight);
            canvas.drawRoundRect(rect, 10, 10, paint);

            // Draw value
            textPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(arrayData[i]),
                x + elementWidth / 2,
                startY + elementHeight / 2 + textSize / 3,
                textPaint);

            // Draw label if exists
            if (elementLabels.containsKey(i)) {
                labelPaint.setColor(Color.BLACK);
                canvas.drawText(elementLabels.get(i),
                    x + elementWidth / 2,
                    startY - 10,
                    labelPaint);
            }

            // Draw border
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.BLACK);
            canvas.drawRoundRect(rect, 10, 10, paint);

            // Draw queue indicators
            if (i == 0) {
                labelPaint.setColor(Color.RED);
                canvas.drawText("FRONT", x + elementWidth / 2, startY - 30, labelPaint);
            }
            if (i == arrayData.length - 1) {
                labelPaint.setColor(Color.BLUE);
                canvas.drawText("REAR", x + elementWidth / 2, startY - 30, labelPaint);
            }
        }

        // Draw queue arrows
        for (int i = 0; i < arrayData.length - 1; i++) {
            int x1 = startX + i * elementSpacing + elementWidth;
            int x2 = startX + (i + 1) * elementSpacing;
            int y = startY + elementHeight / 2;

            canvas.drawLine(x1, y, x2, y, pointerPaint);
            drawArrow(canvas, x1, y, x2, y);
        }
    }

    private void drawArrow(Canvas canvas, float x1, float y1, float x2, float y2) {
        float angle = (float) Math.atan2(y2 - y1, x2 - x1);
        float arrowLength = 15;

        // Calculate arrow points
        float x3 = x2 - arrowLength * (float) Math.cos(angle - Math.PI / 6);
        float y3 = y2 - arrowLength * (float) Math.sin(angle - Math.PI / 6);
        float x4 = x2 - arrowLength * (float) Math.cos(angle + Math.PI / 6);
        float y4 = y2 - arrowLength * (float) Math.sin(angle + Math.PI / 6);

        // Draw arrow lines
        canvas.drawLine(x2, y2, x3, y3, pointerPaint);
        canvas.drawLine(x2, y2, x4, y4, pointerPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && callback != null) {
            float x = event.getX();
            float y = event.getY();

            // Check which element was clicked
            int clickedIndex = getClickedElement(x, y);
            if (clickedIndex != -1) {
                callback.onElementClicked(clickedIndex);
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    private int getClickedElement(float touchX, float touchY) {
        switch (dataType) {
            case "Array":
            case "Stack":
            case "Queue":
                return getClickedArrayElement(touchX, touchY);
            case "Linked List":
            case "Binary Tree":
            case "Graph":
                return getClickedNode(touchX, touchY);
            default:
                return -1;
        }
    }

    private int getClickedArrayElement(float touchX, float touchY) {
        if (dataType.equals("Array")) {
            int startX = padding;
            int startY = getHeight() / 2 - elementHeight / 2;

            for (int i = 0; i < arrayData.length; i++) {
                int x = startX + i * (elementWidth + padding);
                int y = startY;

                if (touchX >= x && touchX <= x + elementWidth &&
                    touchY >= y && touchY <= y + elementHeight) {
                    return i;
                }
            }
        } else if (dataType.equals("Stack")) {
            int centerX = getWidth() / 2;
            int startY = getHeight() - padding - elementHeight;

            for (int i = arrayData.length - 1; i >= 0; i--) {
                int y = startY - (arrayData.length - 1 - i) * (elementHeight + 5);
                RectF rect = new RectF(centerX - elementWidth / 2, y,
                    centerX + elementWidth / 2, y + elementHeight);

                if (rect.contains(touchX, touchY)) {
                    return i;
                }
            }
        } else if (dataType.equals("Queue")) {
            int startY = getHeight() / 2 - elementHeight / 2;
            int elementSpacing = elementWidth + 20;
            int totalWidth = arrayData.length * elementSpacing;
            int startX = (getWidth() - totalWidth) / 2;

            for (int i = 0; i < arrayData.length; i++) {
                int x = startX + i * elementSpacing;
                RectF rect = new RectF(x, startY, x + elementWidth, startY + elementHeight);

                if (rect.contains(touchX, touchY)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private int getClickedNode(float touchX, float touchY) {
        for (int i = 0; i < arrayData.length; i++) {
            Point pos = nodePositions.get(i);
            if (pos == null) continue;

            float distance = (float) Math.sqrt(
                Math.pow(touchX - pos.x, 2) + Math.pow(touchY - pos.y, 2));

            if (distance <= nodeRadius) {
                return i;
            }
        }
        return -1;
    }
}
