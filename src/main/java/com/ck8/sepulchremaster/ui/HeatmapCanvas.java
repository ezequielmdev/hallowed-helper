package com.ck8.sepulchremaster.ui;

import com.ck8.sepulchremaster.heatmap.HeatmapService;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;
import net.runelite.client.ui.FontManager;

/**
 * Retrospective sidebar heatmap canvas visualizing historical mistake density per floor.
 * Strictly retrospective (never indicates real-time trap safety).
 */
public class HeatmapCanvas extends JPanel
{
	private List<HeatmapService.HeatmapCell> cells = List.of();
	private int floorNumber = 1;

	public HeatmapCanvas()
	{
		setPreferredSize(new Dimension(205, 130));
		setBackground(new Color(24, 24, 30));
		setOpaque(true);
	}

	public void setData(int floorNumber, List<HeatmapService.HeatmapCell> cells)
	{
		this.floorNumber = floorNumber;
		this.cells = cells != null ? cells : List.of();
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int w = getWidth();
		int h = getHeight();
		int pad = 8;
		int gridW = Math.max(16, w - pad * 2);
		int gridH = Math.max(16, h - pad * 2 - 14);
		double cellW = gridW / 16.0;
		double cellH = gridH / 16.0;

		g2.setColor(new Color(42, 42, 52));
		for (int i = 0; i <= 16; i += 2)
		{
			int x = pad + (int) Math.round(i * cellW);
			int y = pad + (int) Math.round(i * cellH);
			g2.drawLine(x, pad, x, pad + gridH);
			g2.drawLine(pad, y, pad + gridW, y);
		}

		for (HeatmapService.HeatmapCell c : cells)
		{
			int x = pad + (int) Math.round(c.getGridX() * cellW);
			int y = pad + gridH - (int) Math.round((c.getGridY() + 1) * cellH);
			float intensity = (float) Math.max(0.15, Math.min(1.0, c.getNormalizedIntensity()));
			Color heat = new Color(
				255,
				(int) (185 * (1.0f - intensity)),
				45,
				(int) (80 + 165 * intensity)
			);
			g2.setColor(heat);
			g2.fillRect(x, y, Math.max(4, (int) Math.ceil(cellW)), Math.max(4, (int) Math.ceil(cellH)));
		}

		g2.setFont(FontManager.getRunescapeSmallFont());
		g2.setColor(Color.LIGHT_GRAY);
		g2.drawString("Floor " + floorNumber + " Retrospective Mistakes (" + cells.size() + " hotspots)", pad, h - 4);
		g2.dispose();
	}
}
