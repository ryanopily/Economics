package com.ryansmarcil.economics;

import java.util.UUID;

public class Exchange
{
	public final UUID productUUID;
	public final UUID paymentUUID;
	
	public Exchange(final UUID productUUID, final UUID paymentUUID)
	{
		this.productUUID = productUUID;
		this.paymentUUID = paymentUUID;
	}
	
	@Override
	public boolean equals(final Object object)
	{
		if(object instanceof Exchange)
		{
			final Exchange exchange = (Exchange) object;
			return
				this.productUUID.equals(exchange.productUUID) &&
				this.paymentUUID.equals(exchange.paymentUUID);
		}
		else
		{
			return false;
		}
	}
	
	@Override
	public int hashCode()
	{
		return this.productUUID.hashCode() * this.paymentUUID.hashCode();
	}
}