package com.ryansmarcil.economics;

import java.math.BigDecimal;

import java.util.Optional;
import java.util.UUID;

public interface Economy
{
	enum Error
	{
		UNKNOWN,
		UNSUPPORTED_OPERATION,
		INVALID_OBSERVER,	
		INVALID_PRODUCT_NAME,
		INVALID_PRODUCT_QUANTITY,
		INVALID_PRODUCT_UUID,
		INVALID_PAYMENT_NAME,
		INVALID_PAYMENT_QUANTITY,
		INVALID_PAYMENT_UUID,
		INVALID_EXCHANGE_UUID,
		INVALID_FLOOR,
		INVALID_CEILING,
		SUPPLY_CHECK_FAILED,
		DEMAND_CHECK_FAILED;
	}
	
	Error error();
	
	interface Observer
	{
		default void createProduct(final String name, final BigDecimal quantity) 
		{
			// TODO
		}
		default void deleteProduct(final UUID productUUID) 
		{
			// TODO
		}
		default void createExchange(final UUID productUUID, final UUID paymentUUID) 
		{
			// TODO
		}
		default void deleteExchange(final UUID exchangeUUID) 
		{
			// TODO
		}
		
		default void createProduct(final Error error) 
		{
			// TODO
		}
		default void deleteProduct(final Error error) 
		{
			// TODO
		}
		default void createExchange(final Error error) 
		{
			// TODO
		}
		default void deleteExchange(final Error error) 
		{
			// TODO
		}
	}
	
	boolean addObserver(Observer observer);
	boolean removeObserver(Observer observer);
	
	Optional<UUID> createProduct(String name, BigDecimal quantity);
	Optional<Product> getProduct(UUID productUUID);
	Optional<Iterable<UUID>> getProductByName(String name);
	boolean deleteProduct(UUID productUUID);
	
	Optional<UUID> createExchange(UUID productUUID, UUID paymentUUID);
	Optional<Exchange> getExchange(UUID exchangeUUID);
	Optional<Iterable<UUID>> getExchangeByProduct(UUID productUUID);
	Optional<Iterable<UUID>> getExchangeByPayment(UUID paymentUUID);
	boolean deleteExchange(UUID exchangeUUID);
	
	boolean limitSupply(String productName, BigDecimal floor, BigDecimal ceiling);
	boolean deleteSupplyLimit(String productName);
	
	boolean limitDemand( String productName, String paymentName, BigDecimal floor, BigDecimal ceiling);
	boolean deleteDemandLimit(String productName, String paymentName);
}