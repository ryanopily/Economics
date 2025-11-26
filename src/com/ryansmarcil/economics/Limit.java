package com.ryansmarcil.economics;

import java.math.BigDecimal;

public class Limit
{
	public final BigDecimal floor;
	public final BigDecimal ceiling;
	
	public Limit(final BigDecimal floor, final BigDecimal ceiling)
	{
		this.floor = floor;
		this.ceiling = ceiling;
	}
	
	public boolean contains(final BigDecimal quantity)
	{
		return 
			quantity != null &&
			floor.compareTo(quantity) <= 0 &&
			ceiling.compareTo(quantity) >= 0;
	}
	
	@Override
	public boolean equals(final Object object)
	{
		if(object instanceof Limit)
		{
			final Limit limit = (Limit) object;
			return
				this.floor.equals(limit.floor) &&
				this.ceiling.equals(limit.ceiling);
		}
		return false;
	}
	
	@Override
	public int hashCode()
	{
		return this.floor.hashCode() * this.ceiling.hashCode();
	}
}