package com.ryansmarcil.economics;

import java.util.UUID;

/**
 * Represents a payment being offered for a product
 */
public class Exchange
{
	/** UUID of the product **/
	public final UUID productUUID;
	
	/** UUID of the payment **/
	public final UUID paymentUUID;
	
	Exchange(final UUID productUUID, final UUID paymentUUID)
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