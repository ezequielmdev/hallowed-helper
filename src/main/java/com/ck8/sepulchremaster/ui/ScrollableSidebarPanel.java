package com.ck8.sepulchremaster.ui;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import net.runelite.client.ui.PluginPanel;

/**
 * Width-constrained scrollable panel so Swing content wraps cleanly inside RuneLite's 225px sidebar.
 */
public class ScrollableSidebarPanel extends JPanel implements Scrollable
{
	public ScrollableSidebarPanel(LayoutManager layout)
	{
		super(layout);
	}

	@Override
	public Dimension getPreferredSize()
	{
		Dimension pref = super.getPreferredSize();
		int width = getParent() != null && getParent().getWidth() > 0
			? getParent().getWidth()
			: PluginPanel.PANEL_WIDTH;
		return new Dimension(width, pref.height);
	}

	@Override
	public Dimension getPreferredScrollableViewportSize()
	{
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
	{
		return 16;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
	{
		return 48;
	}

	@Override
	public boolean getScrollableTracksViewportWidth()
	{
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight()
	{
		return false;
	}
}
