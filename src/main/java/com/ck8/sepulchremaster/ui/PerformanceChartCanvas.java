package com.ck8.sepulchremaster.ui;

import com.ck8.sepulchremaster.model.RunRecord;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import net.runelite.client.ui.FontManager;

/**
 * Compact bar chart displaying recent completed run times inside the Stats tab.
 */
public class PerformanceChartCanvas extends JPanel
{
	private List<Long> durationsMs = List.of();

	public PerformanceChartCanvas()
	{
		setPreferredSize(new Dimension(205, 86));
		setBackground(new Color(24, 24, 30));
		setOpaque(true);
	}

	public void setRuns(List<RunRecord> history)
	{
		List<Long> recent = new ArrayList<>();
		if (history != null)
		{
			for (RunRecord r : history)
			{
				if (r.isCompleted() && r.getTotalDurationMs() > 0L)
				{
					recent.add(0, r.getTotalDurationMs());
					if (recent.size() >= 15)
					{
						break;
					}
				}
			}
		}
		this.durationsMs = recent;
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

		if (durationsMs.isEmpty())
		{
			g2.setFont(FontManager.getRunescapeSmallFont());
			g2.setColor(Color.GRAY);
			g2.drawString("No completed runs recorded yet.", pad, h / 2);
			g2.dispose();
			return;
		}

		long maxMs = durationsMs.stream().mapToLong(Long::longValue).max().orElse(1L);
		int chartH = h - 24;
		int barCount = durationsMs.size();
		int barW = Math.max(4, (w - pad * 2) / Math.max(1, barCount) - 2);

		for (int i = 0; i < barCount; i++)
		{
			long d = durationsMs.get(i);
			int bh = Math.max(4, (int) Math.round((d / (double) maxMs) * chartH));
			int bx = pad + i * (barW + 2);
			int by = pad + (chartH - bh);
			g2.setColor(new Color(75, 180, 235));
			g2.fillRect(bx, by, barW, bh);
		}

		g2.setFont(FontManager.getRunescapeSmallFont());
		g2.setColor(Color.LIGHT_GRAY);
		g2.drawString("Recent " + barCount + " completed run times", pad, h - 4);
		g2.dispose();
	}
}
