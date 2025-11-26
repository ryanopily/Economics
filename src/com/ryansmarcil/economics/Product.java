package com.ryansmarcil.economics;

import java.math.BigDecimal;

public class Product
{
	public final String name;
	public final BigDecimal quantity;
	
	public Product(final String name, final BigDecimal quantity)
	{
		this.name = name;
		this.quantity = quantity;
	}
	
	@Override
	public boolean equals(final Object object)
	{
		if(object instanceof Product)
		{
			final Product product = (Product) object;
			return
				this.name.equals(product.name) &&
				this.quantity.equals(product.quantity);
		}
		else
		{
			return false;
		}
	}
	
	@Override
	public int hashCode()
	{
		return name.hashCode() * quantity.hashCode();
	}
}