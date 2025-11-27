package com.ryansmarcil.economics;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class MemoryEconomy implements Economy
{
	private Error error = Error.UNKNOWN;
	
	private final List<Economy.Observer> observerList;
	private final Map<UUID, Product> productMap;
	private final Map<UUID, Exchange> exchangeMap;
	private final Map<Object, List<UUID>> relationMap;
	private final Map<String, Map<String, Limit>> limitMap;
	
	public MemoryEconomy()
	{
		this.observerList = new ArrayList<>();
		this.productMap = new HashMap<>();
		this.exchangeMap = new HashMap<>();
		this.relationMap = new HashMap<>();
		this.limitMap = new HashMap<>();
	}
	
	public Error error()
	{
		return this.error;
	}
	
	public boolean addObserver(final Observer observer)
	{
		if(observer != null && observerList.contains(observer) == false)
		{
			observerList.add(observer);
			return true;
		}
		else
		{
			this.error = Error.INVALID_OBSERVER;
			return false;
		}
	}
	
	public boolean removeObserver(final Observer observer)
	{
		if(observer != null && observerList.contains(observer))
		{
			observerList.remove(observer);
			return true;
		}
		else
		{
			this.error = Error.INVALID_OBSERVER;
			return false;
		}
	}

	public Optional<UUID> createProduct(final String name, final BigDecimal quantity)
	{	
		if(name == null)
		{
			this.error = Error.INVALID_PRODUCT_NAME;
		}
		else if(quantity == null)
		{
			this.error = Error.INVALID_PRODUCT_QUANTITY;
		}
		else if(checkSupplyLimit(name, quantity) == false)
		{
			this.error = Error.SUPPLY_CHECK_FAILED;
		}
		else
		{
			final UUID productUUID = UUID.randomUUID();
			this.productMap.put(productUUID, new Product(name, quantity));
			this.relationMap.put(productUUID, new ArrayList<UUID>(0));
			this.relationMap.computeIfAbsent(name, (n) -> new ArrayList<>(1)).add(productUUID);
			this.observerList.forEach(o -> o.createProduct(name, quantity));
			return Optional.<UUID>of(productUUID);
		}

		this.observerList.forEach(o -> o.createProduct(this.error));
		return Optional.<UUID>empty();
	}
	
	public Optional<Product> getProduct(final UUID productUUID)
	{
		final Product product = this.productMap.get(productUUID);
		
		if(product == null)
		{
			this.error = Error.INVALID_PRODUCT_UUID;
		}
		else
		{
			return Optional.<Product>of(product);
		}
	
		return Optional.<Product>empty();
	}
	
	public Optional<Iterable<UUID>> getProductByName(final String name)
	{
		final List<UUID> productList = this.relationMap.get(name);
	
		if(productList == null)
		{
			this.error = Error.INVALID_PRODUCT_NAME;
		}
		else
		{
			final Iterable<UUID> productIterator = () -> productList.stream()
				.iterator();
			return Optional.<Iterable<UUID>>of(productIterator);
		}

		return Optional.<Iterable<UUID>>empty();
	}
	
	public boolean deleteProduct(final UUID productUUID)
	{
		final Product product = this.productMap.get(productUUID);

		if(product == null)
		{
			this.error = Error.INVALID_PRODUCT_UUID;
		}
		else
		{
			final List<UUID> exchangeList = this.relationMap.get(productUUID);
			{
				while(exchangeList.isEmpty() == false)
				{
					this.deleteExchange(exchangeList.get(0));
				}
			}
			
			final List<UUID> productList = this.relationMap.get(product.name);
			{
				productList.remove(productUUID);
				if(productList.isEmpty())
				{
					this.relationMap.remove(product.name);
				}
			}
			
			this.relationMap.remove(productUUID);
			this.productMap.remove(productUUID);
			this.observerList.forEach(o -> o.deleteProduct(productUUID));
			return true;
		}

		this.observerList.forEach(o -> o.deleteProduct(this.error));
		return false;
	}
	
	public Optional<UUID> createExchange(final UUID productUUID, final UUID paymentUUID)
	{
		final Product product = productMap.get(productUUID);
		final Product payment = productMap.get(paymentUUID);

		if(product == null)
		{
			this.error = Error.INVALID_PRODUCT_UUID;
		}
		else if(payment == null)
		{
			this.error = Error.INVALID_PAYMENT_UUID;
		}
		else if(checkDemandLimit(product.name, payment.name, payment.quantity) == false)
		{
			this.error = Error.DEMAND_CHECK_FAILED;
		}
		else 
		{
			final UUID exchangeUUID = UUID.randomUUID();
			this.exchangeMap.put(exchangeUUID, new Exchange(productUUID, paymentUUID));
			this.relationMap.get(productUUID).add(exchangeUUID);
			this.relationMap.get(paymentUUID).add(exchangeUUID);
			this.observerList.forEach(o -> o.createExchange(productUUID, paymentUUID));
			return Optional.<UUID>of(exchangeUUID);
		}
	
		this.observerList.forEach(o -> o.createExchange(this.error));
		return Optional.<UUID>empty();
	}
	
	public Optional<Exchange> getExchange(final UUID exchangeUUID)
	{
		final Exchange exchange = this.exchangeMap.get(exchangeUUID);

		if(exchange == null)
		{
			this.error = Error.INVALID_EXCHANGE_UUID;
		}
		else
		{
			return Optional.<Exchange>of(exchange);
		}

		return Optional.<Exchange>empty();
	}
	
	public Optional<Iterable<UUID>> getExchangeByProduct(final UUID productUUID)
	{
		final List<UUID> exchangeList = this.relationMap.get(productUUID);

		if(exchangeList == null)
		{
			this.error = Error.INVALID_PRODUCT_UUID;
		}
		else
		{
			final Iterable<UUID> exchangeIterator = () -> exchangeList.stream()
				.filter(i -> productUUID.equals(this.exchangeMap.get(i).productUUID))
				.iterator();
			return Optional.<Iterable<UUID>>of(exchangeIterator);
		}

		return Optional.<Iterable<UUID>>empty();
	}
	
	public Optional<Iterable<UUID>> getExchangeByPayment(final UUID paymentUUID)
	{
		final List<UUID> exchangeList = this.relationMap.get(paymentUUID);

		if(exchangeList == null)
		{
			this.error = Error.INVALID_PAYMENT_UUID;
		}
		else
		{
			final Iterable<UUID> exchangeIterator = () -> exchangeList.stream()
				.filter(i -> paymentUUID.equals(this.exchangeMap.get(i).paymentUUID))
				.iterator();
			return Optional.<Iterable<UUID>>of(exchangeIterator);
		}

		return Optional.<Iterable<UUID>>empty();
	}
	
	public boolean deleteExchange(final UUID exchangeUUID)
	{
		final Exchange exchange = this.exchangeMap.get(exchangeUUID);

		if(exchange == null)
		{
			this.error = Error.INVALID_EXCHANGE_UUID;
		}
		else
		{
			this.relationMap.get(exchange.productUUID).remove(exchangeUUID);
			this.relationMap.get(exchange.paymentUUID).remove(exchangeUUID);
			this.exchangeMap.remove(exchangeUUID);
			this.observerList.forEach(o -> o.deleteExchange(exchangeUUID));
			return true;
		}

		this.observerList.forEach(o -> o.deleteExchange(this.error));
		return false;
	}
	
	public boolean limitSupply(final String productName, final BigDecimal floor, final BigDecimal ceiling)
	{
		if(productName == null)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else if(floor == null)
		{
			this.error = Economy.Error.INVALID_FLOOR;
		}
		else if(ceiling == null)
		{
			this.error = Economy.Error.INVALID_CEILING;
		}
		else
		{
			final Map<String, Limit> productControls = this.limitMap.computeIfAbsent(productName, (_) -> new HashMap<>());
			productControls.put(productName, new Limit(floor, ceiling));
			return true;
		}

		return false;
	}
	
	private boolean checkSupplyLimit(final String productName, final BigDecimal quantity)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);
		if(productControls == null)
		{
			return true;
		}
		
		final Limit supplyLimit = productControls.get(productName);
		return supplyLimit == null || supplyLimit.contains(quantity);
	}
	
	public Optional<Limit> getSupplyLimit(final String productName)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);
		if(productControls == null || productControls.containsKey(productName) == false)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else 
		{
			final Limit limit = productControls.get(productName);
			return Optional.<Limit>of(limit);
		}
		
		return Optional.<Limit>empty();
	}
	
	public boolean deleteSupplyLimit(final String productName)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);

		if(productControls == null || productControls.containsKey(productName) == false)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else
		{
			productControls.remove(productName);
			return true;
		}

		return false;
	}
	
	public boolean limitDemand(final String productName, final String paymentName, final BigDecimal floor, final BigDecimal ceiling)
	{
		if(productName == null)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else if(paymentName == null)
		{
			this.error = Economy.Error.INVALID_PAYMENT_NAME;
		}
		else if(floor == null)
		{
			this.error = Economy.Error.INVALID_FLOOR;
		}
		else if(ceiling == null)
		{
			this.error = Economy.Error.INVALID_CEILING;
		}
		else
		{
			final Map<String, Limit> productControls = this.limitMap.computeIfAbsent(productName, (_) -> new HashMap<>());
			productControls.put(paymentName, new Limit(floor, ceiling));
			return true;
		}

		return false;
	}
	
	private boolean checkDemandLimit(final String productName, final String paymentName, final BigDecimal quantity)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);
		if(productControls == null)
		{
			return true;
		}
		
		final Limit demandLimit = productControls.get(paymentName);
		return demandLimit == null || demandLimit.contains(quantity);
	}
	
	public Optional<Limit> getDemandLimit(String productName, String paymentName)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);
		
		if(productControls == null)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else if(productControls.containsKey(paymentName) == false)
		{
			this.error = Economy.Error.INVALID_PAYMENT_NAME;
		}
		else
		{
			final Limit limit = productControls.get(paymentName);
			return Optional.<Limit>of(limit);
		}
		
		return Optional.<Limit>empty();
	}
	
	public boolean deleteDemandLimit(final String productName, final String paymentName)
	{
		final Map<String, Limit> productControls = this.limitMap.get(productName);

		if(productControls == null)
		{
			this.error = Economy.Error.INVALID_PRODUCT_NAME;
		}
		else if(productControls.containsKey(paymentName) == false)
		{
			this.error = Economy.Error.INVALID_PAYMENT_NAME;
		}
		else
		{
			productControls.remove(paymentName);
			return true;
		}

		return false;
	}
}