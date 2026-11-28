package io.github.gokfzy.impl.gui;

import io.github.gokfzy.core.cell.attribute.Pos;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public class GridPanel extends JPanel {

    private static final double MIN_SCALE = 5;
    private static final double MAX_SCALE = 1000;
    private static final double MIN_GRID_PX = 4;
    private static final double MIN_TICK_PX = 10;
    private static final double MIN_LABEL_PX = 55;

    private BigInteger viewOriginCol = BigInteger.ZERO;
    private BigInteger viewOriginRow = BigInteger.ZERO;
    private double viewFracX = 0;
    private double viewFracY = 0;
    private double scale = 40;

    private boolean initialized = false;
    private Point lastDrag;

    private final Map<Pos, Color> filledCells = new HashMap<>();

    private CellClickListener cellClickListener;

    public GridPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 700));

        MouseAdapter h = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                lastDrag = e.getPoint();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }
            @Override public void mouseReleased(MouseEvent e) {
                lastDrag = null;
                setCursor(Cursor.getDefaultCursor());
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (lastDrag == null) return;
                shiftView(
                        -(double)(e.getX() - lastDrag.x) / scale,
                        -(double)(e.getY() - lastDrag.y) / scale);
                lastDrag = e.getPoint();
                repaint();
            }
            @Override public void mouseClicked(MouseEvent e) { handleClick(e); }
            @Override public void mouseWheelMoved(MouseWheelEvent e) {
                double factor = e.getWheelRotation() < 0 ? 1.1 : 1.0 / 1.1;
                double newScale = Math.max(GridPanel.MIN_SCALE, Math.min(GridPanel.MAX_SCALE, scale * factor));
                if (newScale == scale) return;
                double dX = (double) e.getX() / scale - (double) e.getX() / newScale;
                double dY = (double)(e.getY()) / scale - (double)(e.getY()) / newScale;
                scale = newScale;
                shiftView(dX, dY);
                repaint();
            }
        };
        addMouseListener(h);
        addMouseMotionListener(h);
        addMouseWheelListener(h);
    }

    public void setCellClickListener(CellClickListener l) { this.cellClickListener = l; }

    private void shiftView(double deltaX, double deltaY) {
        double nx = viewFracX + deltaX;
        long ix = (long) Math.floor(nx);
        viewFracX = nx - ix;
        if (ix != 0) viewOriginCol = viewOriginCol.add(BigInteger.valueOf(ix));

        // Y轴翻转：向上拖动使视口上移（看到更大行号）
        double ny = viewFracY - deltaY;
        long iy = (long) Math.floor(ny);
        viewFracY = ny - iy;
        if (iy != 0) viewOriginRow = viewOriginRow.add(BigInteger.valueOf(iy));
    }

    private BigInteger pixelToCol(int px) {
        long local = (long) Math.floor(viewFracX + px / scale);
        return viewOriginCol.add(BigInteger.valueOf(local));
    }
    private BigInteger pixelToRow(int py) {
        long local = (long) Math.floor(viewFracY - (double) py / scale);
        return viewOriginRow.add(BigInteger.valueOf(local));
    }

    private void handleClick(MouseEvent e) {
        if (e.getClickCount() == 2) {
            resetView();
            repaint();
            return;
        }
        BigInteger col = pixelToCol(e.getX());
        BigInteger row = pixelToRow(e.getY());

        if (cellClickListener != null) cellClickListener.cellClicked(Pos.of(col, row), e);
    }

    private void resetView() {
        scale = 40;
        initView();
        repaint();
    }

    private void initView() {
        double x = -(getWidth()  / 2.0) / scale;
        double y =  (getHeight() / 2.0) / scale;
        double fx = Math.floor(x), fy = Math.floor(y);
        viewOriginCol = BigInteger.valueOf((long) fx);
        viewFracX = x - fx;
        viewOriginRow = BigInteger.valueOf((long) fy);
        viewFracY = y - fy;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!initialized && getWidth() > 0 && getHeight() > 0) {
            initView();
            initialized = true;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawCellBackgrounds(g2);
        drawGrid(g2);
        drawAxes(g2);

        g2.dispose();
    }

    private long maxLocalCol() { return (long) Math.floor(viewFracX + getWidth()  / scale); }
    // 翻转后：屏幕顶端对应行 viewOriginRow，向下显示 viewOriginRow - i
    private long maxRowOffset() { return (long) Math.floor(getHeight() / scale - viewFracY); }

    private void drawGrid(Graphics2D g2) {
        if (scale < MIN_GRID_PX) return;
        g2.setColor(new Color(232, 232, 232));
        g2.setStroke(new BasicStroke(1f));

        long maxCol = maxLocalCol();
        for (long i = 0; i <= maxCol; i++) {
            int x = (int) Math.round((i - viewFracX) * scale);
            g2.drawLine(x, 0, x, getHeight());
        }
        long maxRow = maxRowOffset();
        for (long i = 0; i <= maxRow; i++) {
            int y = (int) Math.round((viewFracY + i) * scale);
            g2.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawCellBackgrounds(Graphics2D g2) {
        if (filledCells.isEmpty()) return;
        int w = getWidth(), h = getHeight();
        int sz = (int) scale;

        for (Map.Entry<Pos, Color> en : filledCells.entrySet()) {
            BigInteger relCol = en.getKey().x().subtract(viewOriginCol);
            BigInteger relRow = en.getKey().y().subtract(viewOriginRow);
            if (relCol.bitLength() > 62 || relRow.bitLength() > 62) continue;
            long rc = relCol.longValue(), rr = relRow.longValue();

            int x0 = (int) Math.round((rc - viewFracX) * scale);
            int y0 = (int) Math.round((viewFracY - rr - 1) * scale);

            if (x0 + sz < 0 || x0 > w || y0 + sz < 0 || y0 > h) continue;

            g2.setColor(en.getValue());
            g2.fillRect(x0, y0, sz, sz);
        }
    }

    private void drawAxes(Graphics2D g2) {
        int w = getWidth(), h = getHeight();

        boolean xAxisVisible = false;
        double xAxisScreenY = 0;
        // 数学 y = 0 的屏幕位置
        double y = (viewOriginRow.doubleValue() + viewFracY) * scale;
        if (y >= 0 && y <= h) { xAxisVisible = true; xAxisScreenY = y; }
        boolean yAxisVisible = false;
        double yAxisScreenX = 0;
        double x = -(viewOriginCol.doubleValue() + viewFracX) * scale;
        if (x >= 0 && x <= w) { yAxisVisible = true; yAxisScreenX = x; }

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(2f));
        int ax = (int) Math.round(yAxisScreenX);
        int ay = (int) Math.round(xAxisScreenY);

        if (yAxisVisible) {
            g2.drawLine(ax, 0, ax, h);
            g2.fillPolygon(new int[]{ax, ax - 5, ax + 5}, new int[]{2, 13, 13}, 3);
        }
        if (xAxisVisible) {
            g2.drawLine(0, ay, w, ay);
            g2.fillPolygon(new int[]{w - 2, w - 13, w - 13}, new int[]{ay, ay - 5, ay + 5}, 3);
        }
        drawTicks(g2, ax, ay, yAxisVisible, xAxisVisible);
    }

    private BigInteger chooseLabelStep() {
        BigInteger base = BigInteger.ONE;
        BigInteger[] mults = {BigInteger.ONE, BigInteger.valueOf(2), BigInteger.valueOf(5)};
        while (true) {
            for (BigInteger m : mults) {
                BigInteger step = base.multiply(m);
                if (step.doubleValue() * scale >= MIN_LABEL_PX) return step;
            }
            base = base.multiply(BigInteger.TEN);
        }
    }

    private void drawTicks(Graphics2D g2, int ax, int ay, boolean yV, boolean xV) {
        BigInteger labelStep = chooseLabelStep();
        boolean drawTick = scale >= MIN_TICK_PX;
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(1f));

        if (xV) {
            long maxCol = maxLocalCol();
            for (long i = 0; i <= maxCol; i++) {
                BigInteger col = viewOriginCol.add(BigInteger.valueOf(i));
                if (col.signum() == 0) continue;
                int x = (int) Math.round((i - viewFracX) * scale);
                if (drawTick) g2.drawLine(x, ay - 4, x, ay + 4);
                if (col.mod(labelStep).signum() == 0) {
                    String s = formatBig(col);
                    g2.drawString(s, x - fm.stringWidth(s) / 2, ay + fm.getAscent() + 6);
                }
            }
        }
        if (yV) {
            long maxRow = maxRowOffset();
            for (long i = 0; i <= maxRow; i++) {
                // 翻转：屏幕向下是行号递减方向
                BigInteger row = viewOriginRow.subtract(BigInteger.valueOf(i));
                if (row.signum() == 0) continue;
                int y = (int) Math.round((viewFracY + i) * scale);
                if (drawTick) g2.drawLine(ax - 4, y, ax + 4, y);
                if (row.mod(labelStep).signum() == 0) {
                    String s = formatBig(row);
                    g2.drawString(s, ax - fm.stringWidth(s) - 7, y + fm.getAscent() / 2 - 1);
                }
            }
        }
        if (xV && yV) g2.drawString("O", ax + 5, ay + fm.getAscent() + 2);
    }

    private static String formatBig(BigInteger n) {
        String s = n.toString();
        if (s.length() <= 18) return s;
        return s.charAt(0) + "." + s.substring(1, 3) + "e" + (s.length() - 1);
    }

    public void setCellColor(Pos pos, Color color) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> setCellColor(pos, color));
            return;
        }
        if (color == null) {
            filledCells.remove(pos);
        } else {
            filledCells.put(pos, color);
        }
        repaint();
    }

    public void clearAllCellColor() { filledCells.clear(); repaint(); }
}