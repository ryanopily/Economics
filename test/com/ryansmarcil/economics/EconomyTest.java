package com.ryansmarcil.economics;

import java.math.BigDecimal;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import java.util.function.Supplier;

import java.util.stream.Stream;

public final class EconomyTest
{
	private EconomyTest() {}
	
	public static void main(final String[] args)
	{
		System.out.println("\nTesting MemoryEconomy...\n");
		test(MemoryEconomy::new);
	}
	
	private static final class ObserverTest implements Economy.Observer
	{
		public boolean isPassed = false;
		public boolean isFailed = false;
		
		@Override
		public void createProduct(final String name, final BigDecimal quantity) 
		{
			this.isPassed = true;
		}
		
		@Override
		public  void deleteProduct(final UUID productUUID) 
		{
			this.isPassed = true;
		}
		
		@Override
		public void createExchange(final UUID productUUID, final UUID paymentUUID) 
		{
			this.isPassed = true;
		}
		
		@Override
		public void deleteExchange(final UUID exchangeUUID) 
		{
			this.isPassed = true;
		}
		
		@Override
		public void createProduct(final Economy.Error error) 
		{
			this.isFailed = true;
			System.out.println("test");
		}
		
		@Override
		public void deleteProduct(final Economy.Error error) 
		{
			this.isFailed = true;
		}
		
		@Override
		public void createExchange(final Economy.Error error) 
		{
			this.isFailed = true;
		}
		
		@Override
		public void deleteExchange(final Economy.Error error) 
		{
			this.isFailed = true;
		}
	}
		
	private static void test(final Supplier<Economy> economySupplier)
	{
		try
		{
			System.out.print("createProduct...");
			{
				final Economy economy = economySupplier.get();
				final ObserverTest observerTest = new ObserverTest();
				economy.addObserver(observerTest);
				{
					final Product product = randomProduct();
					final Optional<UUID> productUUID = economy.createProduct(product.name, product.quantity);
					ASSERT(productUUID.isPresent());	
					// Reject null name
					ASSERT(economy.createProduct(null, randomBigDecimal()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject null quantity
					ASSERT(economy.createProduct(randomString(), null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_QUANTITY);
				}
				{
					final int numberOfProducts = 128;
					ASSERT
					(
						Stream.<Product>generate(EconomyTest::randomProduct)
							.limit(numberOfProducts)
							.allMatch(i -> economy.createProduct(i.name, i.quantity).isPresent())
					);
				}
				ASSERT(observerTest.isPassed);
				ASSERT(observerTest.isFailed);
			}
			System.out.println("PASS");
			
			System.out.print("getProduct...");
			{
				final Economy economy = economySupplier.get();
				{
					final Product product = randomProduct();
					final UUID productUUID = economy.createProduct(product.name, product.quantity).get();
					economy.getProduct(productUUID).ifPresentOrElse
					(
						(p) ->
						{
							ASSERT(product.name.equals(p.name));
							ASSERT(product.quantity.equals(p.quantity));
						},
						EconomyTest::FAIL
					);
					// Reject null uuid
					ASSERT(economy.getProduct(null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject random uuid
					ASSERT(economy.getProduct(UUID.randomUUID()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
				}
				{
					final int numberOfProducts = 128;
					
					final Product[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.toArray(Product[]::new);

					final Product[] fetchArray = Arrays.<Product>stream(productArray)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.flatMap(i -> economy.getProduct(i).stream())
						.toArray(Product[]::new);
						
					ASSERT(Arrays.equals(productArray, fetchArray));
				}
			}
			System.out.println("PASS");
		
			System.out.print("deleteProduct...");
			{
				final Economy economy = economySupplier.get();
				final ObserverTest observerTest = new ObserverTest();
				economy.addObserver(observerTest);
				{
					final Product product = randomProduct();
					final UUID productUUID = economy.createProduct(product.name, product.quantity).get();
					ASSERT(economy.deleteProduct(productUUID) == true);
					ASSERT(economy.getProduct(productUUID).isEmpty());
					ASSERT(economy.deleteProduct(productUUID) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject null uuid
					ASSERT(economy.deleteProduct(null) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject random uuid
					ASSERT(economy.deleteProduct(UUID.randomUUID()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
				}
				{
					final int numberOfProducts = 128;
					
					final UUID[] uuidArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
						
					ASSERT
					(
						Arrays.<UUID>stream(uuidArray)
							.allMatch(i -> economy.deleteProduct(i))
					);
					ASSERT
					(
						Arrays.<UUID>stream(uuidArray)
							.allMatch(i -> economy.getProduct(i).isEmpty())
					);	
				}
				ASSERT(observerTest.isPassed);
				ASSERT(observerTest.isFailed);
			}
			System.out.println("PASS");
			
			System.out.print("getProductByName...");
			{
				final Economy economy = economySupplier.get();
				{
					final Product product = randomProduct();
					final UUID productUUID = economy.createProduct(product.name, product.quantity).get();
					economy.getProductByName(product.name).ifPresentOrElse
					(
						(i) ->
						{
							for(final UUID u : i)
							{
								final Product p = economy.getProduct(u).get();
								ASSERT(product.name.equals(p.name));
							}
						},
						EconomyTest::FAIL
					);
					// Reject null name
					ASSERT(economy.getProductByName(null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject random name
					ASSERT(economy.getProductByName(product.name + randomString()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					
					economy.deleteProduct(productUUID);
					ASSERT(economy.getProductByName(product.name).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
				}
				{
					final int numberOfProducts = 128;
					
					final String[] names = Stream.<String>generate(EconomyTest::randomString)
						.limit(8)
						.toArray(String[]::new);
						
					Stream.<Product>generate(() -> new Product(names[randomInt(0, names.length - 1)], randomBigDecimal()))
						.limit(numberOfProducts)
						.forEach(i -> economy.createProduct(i.name, i.quantity));
						
					for(final String name : names)
					{
						economy.getProductByName(name).ifPresent
						(
							(i) ->
							{
								for(final UUID u : i)
								{
									final Product p = economy.getProduct(u).get();
									ASSERT(name.equals(p.name));
								}
							}
						);
					}
					
				}
			}
			System.out.println("PASS");
			
			System.out.print("createExchange...");
			{
				final Economy economy = economySupplier.get();
				final ObserverTest observerTest = new ObserverTest();
				economy.addObserver(observerTest);
				{
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(2)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					final Exchange exchange = randomExchange(productArray);
					final Optional<UUID> exchangeUUID = economy.createExchange(exchange.productUUID, exchange.paymentUUID);
					ASSERT(exchangeUUID.isPresent());
					// Reject null product
					ASSERT(economy.createExchange(null, exchange.paymentUUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject random product
					ASSERT(economy.createExchange(UUID.randomUUID(), exchange.paymentUUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject null payment
					ASSERT(economy.createExchange(exchange.productUUID, null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_UUID);
					// Reject random payment
					ASSERT(economy.createExchange(exchange.productUUID, UUID.randomUUID()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_UUID);
					
				}
				{
					final int numberOfProducts = 128;
					final int numberOfExchanges = 128;
					
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
						
					ASSERT
					(
						Stream.<Exchange>generate(() -> randomExchange(productArray))
							.limit(numberOfExchanges)
							.allMatch(i -> economy.createExchange(i.productUUID, i.paymentUUID).isPresent())
					);
				}
				ASSERT(observerTest.isPassed);
				ASSERT(observerTest.isFailed);
			}
			System.out.println("PASS");
			
			System.out.print("getExchange...");
			{
				final Economy economy = economySupplier.get();
				{
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(3)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					final Exchange exchange = new Exchange(productArray[0], productArray[1]);
					final UUID exchangeUUID = economy.createExchange(exchange.productUUID, exchange.paymentUUID).get();
					economy.getExchange(exchangeUUID).ifPresentOrElse
					(
						(e) ->
						{
							ASSERT(exchange.productUUID.equals(e.productUUID));
							ASSERT(exchange.paymentUUID.equals(e.paymentUUID));
						},
						EconomyTest::FAIL
					);
					// Reject null uuid
					ASSERT(economy.getExchange(null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
					// Reject random uuid
					ASSERT(economy.getExchange(UUID.randomUUID()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
					// Delete product should delete exchange
					economy.deleteProduct(exchange.productUUID);
					ASSERT(economy.getExchange(exchangeUUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
					
					final Exchange exchange2 = new Exchange(productArray[1], productArray[2]);
					final UUID exchange2UUID = economy.createExchange(exchange2.productUUID, exchange2.paymentUUID).get();
					ASSERT(economy.getExchange(exchange2UUID).isPresent());
				
					// Delete payment should delete exchange
					economy.deleteProduct(exchange.paymentUUID);
					ASSERT(economy.getExchange(exchange2UUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
				}
				{
					final int numberOfProducts = 128;
					final int numberOfExchanges = 128;
					
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
						
					final Exchange[] exchangeArray = Stream.<Exchange>generate(() -> randomExchange(productArray))
						.limit(numberOfExchanges)
						.toArray(Exchange[]::new);
						
					final Exchange[] fetchArray = Arrays.<Exchange>stream(exchangeArray)
						.map(i -> economy.createExchange(i.productUUID, i.paymentUUID).get())
						.flatMap(i -> economy.getExchange(i).stream())
						.toArray(Exchange[]::new);
						
					ASSERT(Arrays.equals(exchangeArray, fetchArray));
				}
			}
			System.out.println("PASS");
			
			System.out.print("deleteExchange...");
			{
				final Economy economy = economySupplier.get();
				final ObserverTest observerTest = new ObserverTest();
				economy.addObserver(observerTest);
				{
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(2)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					final Exchange exchange = randomExchange(productArray);
					final UUID exchangeUUID = economy.createExchange(exchange.productUUID, exchange.paymentUUID).get();
					ASSERT(economy.deleteExchange(exchangeUUID) == true);
					ASSERT(economy.getExchange(exchangeUUID).isEmpty());
					ASSERT(economy.deleteExchange(exchangeUUID) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
					// Reject null uuid
					ASSERT(economy.deleteExchange(null) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
					// Reject random uuid
					ASSERT(economy.deleteExchange(UUID.randomUUID()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_EXCHANGE_UUID);
				}
				{
					final int numberOfProducts = 128;
					final int numberOfExchanges = 128;
					
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					
					final UUID[] exchangeArray = Stream.<Exchange>generate(() -> randomExchange(productArray))
						.limit(numberOfExchanges)
						.map(i -> economy.createExchange(i.productUUID, i.paymentUUID).get())
						.toArray(UUID[]::new);
						
					ASSERT
					(
						Arrays.<UUID>stream(exchangeArray)
							.allMatch(i -> economy.deleteExchange(i))
					);
					ASSERT
					(
						Arrays.<UUID>stream(exchangeArray)
							.allMatch(i -> economy.getExchange(i).isEmpty())
					);
				}
				ASSERT(observerTest.isPassed);
				ASSERT(observerTest.isFailed);
			}
			System.out.println("PASS");
			
			System.out.print("getExchangeByProduct...");
			{
				final Economy economy = economySupplier.get();
				{
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(3)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					final Exchange exchange = new Exchange(productArray[0], productArray[1]);
					economy.createExchange(exchange.productUUID, exchange.paymentUUID).get();
					economy.getExchangeByProduct(exchange.productUUID).ifPresentOrElse
					(
						(i) ->
						{
							for(final UUID u : i)
							{
								final Exchange e = economy.getExchange(u).get();
								ASSERT(exchange.productUUID.equals(e.productUUID));
							}
						},
						EconomyTest::FAIL
					);
					// Reject null uuid
					ASSERT(economy.getExchangeByProduct(null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Reject random uuid
					ASSERT(economy.getExchangeByProduct(UUID.randomUUID()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					// Delete product should delete exchange
					economy.deleteProduct(exchange.productUUID);
					ASSERT(economy.getExchangeByProduct(exchange.productUUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_UUID);
					
					final Exchange exchange2 = new Exchange(productArray[1], productArray[2]);
					economy.createExchange(exchange2.productUUID, exchange2.paymentUUID).get();
					ASSERT(economy.getExchangeByProduct(exchange2.productUUID).get().iterator().hasNext() == true);
					
					// Delete payment should delete exchange
					economy.deleteProduct(exchange2.paymentUUID);
					ASSERT(economy.getExchangeByProduct(exchange2.productUUID).get().iterator().hasNext() == false);
				}
				{
					final int numberOfProducts = 128;
					final int numberOfExchanges = 128 * 128;
					
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
						
					Stream.<Exchange>generate(() -> randomExchange(productArray))
						.limit(numberOfExchanges)
						.forEach(i -> economy.createExchange(i.productUUID, i.paymentUUID));
						
					for(final UUID product : productArray)
					{
						for(final UUID exchange : economy.getExchangeByProduct(product).get())
						{
							final Exchange e = economy.getExchange(exchange).get();
							ASSERT(product.equals(e.productUUID));
						}
					}
				}
			}
			System.out.println("PASS");
			
			System.out.print("getExchangeByPayment...");
			{
				final Economy economy = economySupplier.get();
				{
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(3)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
					final Exchange exchange = new Exchange(productArray[0], productArray[1]);
					economy.createExchange(exchange.productUUID, exchange.paymentUUID).get();
					economy.getExchangeByPayment(exchange.paymentUUID).ifPresentOrElse
					(
						(i) ->
						{
							for(final UUID u : i)
							{
								final Exchange e = economy.getExchange(u).get();
								ASSERT(exchange.paymentUUID.equals(e.paymentUUID));
							}
						},
						EconomyTest::FAIL
					);
					// Reject null uuid
					ASSERT(economy.getExchangeByPayment(null).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_UUID);
					// Reject random uuid
					ASSERT(economy.getExchangeByPayment(UUID.randomUUID()).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_UUID);
					// Delete product should delete exchange
					economy.deleteProduct(exchange.productUUID);
					ASSERT(economy.getExchangeByPayment(exchange.paymentUUID).get().iterator().hasNext() == false);
					
					final Exchange exchange2 = new Exchange(productArray[1], productArray[2]);
					economy.createExchange(exchange2.productUUID, exchange2.paymentUUID).get();
					ASSERT(economy.getExchangeByPayment(exchange2.paymentUUID).get().iterator().hasNext() == true);
					
					// Delete payment should delete exchange
					economy.deleteProduct(exchange2.paymentUUID);
					ASSERT(economy.getExchangeByPayment(exchange2.paymentUUID).isEmpty());
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_UUID);
				}
				{
					final int numberOfProducts = 128;
					final int numberOfExchanges = 128 * 128;
					
					final UUID[] productArray = Stream.<Product>generate(EconomyTest::randomProduct)
						.limit(numberOfProducts)
						.map(i -> economy.createProduct(i.name, i.quantity).get())
						.toArray(UUID[]::new);
						
					Stream.<Exchange>generate(() -> randomExchange(productArray))
						.limit(numberOfExchanges)
						.forEach(i -> economy.createExchange(i.productUUID, i.paymentUUID));
						
					for(final UUID product : productArray)
					{
						for(final UUID exchange : economy.getExchangeByPayment(product).get())
						{
							final Exchange e = economy.getExchange(exchange).get();
							ASSERT(product.equals(e.paymentUUID));
						}
					}
				}
			}
			System.out.println("PASS");
			
			System.out.print("limitSupply...");
			{
				final Economy economy = economySupplier.get();
				{
					final String productName = randomString();
					final BigDecimal floor = BigDecimal.ZERO;
					final BigDecimal ceiling = new BigDecimal(100);
					ASSERT(economy.limitSupply(productName, randomBigDecimal(), randomBigDecimal()) == true);
					ASSERT(economy.limitSupply(productName, floor, ceiling) == true);
					
					// Reject null product
					ASSERT(economy.limitSupply(null, randomBigDecimal(), randomBigDecimal()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject null floor
					ASSERT(economy.limitSupply(randomString(), null, randomBigDecimal()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_FLOOR);
					// Reject null ceiling
					ASSERT(economy.limitSupply(randomString(), randomBigDecimal(), null) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_CEILING);
					
					ASSERT(economy.createProduct(productName, new BigDecimal(-50)).isEmpty());
					ASSERT(economy.error() == Economy.Error.SUPPLY_CHECK_FAILED);
					
					ASSERT(economy.createProduct(productName, floor).isPresent());
					ASSERT(economy.createProduct(productName, new BigDecimal(50)).isPresent());
					ASSERT(economy.createProduct(productName, ceiling).isPresent());
					
					ASSERT(economy.createProduct(productName, new BigDecimal(150)).isEmpty());
					ASSERT(economy.error() == Economy.Error.SUPPLY_CHECK_FAILED);
				}
			}
			System.out.println("PASS");
			
			System.out.print("deleteSupplyLimit...");
			{
				final Economy economy = economySupplier.get();
				{
					final String productName = randomString();
					economy.limitSupply(productName, randomBigDecimal(), randomBigDecimal());
					ASSERT(economy.deleteSupplyLimit(productName) == true);
					// Reject delete twice
					ASSERT(economy.deleteSupplyLimit(productName) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject null product
					ASSERT(economy.deleteSupplyLimit(null) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject random product
					ASSERT(economy.deleteSupplyLimit(randomString()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
				}
				
			}
			System.out.println("PASS");
			
			System.out.print("limitDemand...");
			{
				final Economy economy = economySupplier.get();
				{
						final String productName = randomString();
						final String paymentName = randomString();
						final BigDecimal floor = BigDecimal.ZERO;
						final BigDecimal ceiling = new BigDecimal(100);
						ASSERT(economy.limitDemand(productName, paymentName, randomBigDecimal(), randomBigDecimal()) == true);
						ASSERT(economy.limitDemand(productName, paymentName, floor, ceiling) == true);
						// Reject null product
						ASSERT(economy.limitDemand(null, paymentName, randomBigDecimal(), randomBigDecimal()) == false);
						ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
						// Reject null payment
						ASSERT(economy.limitDemand(productName, null, randomBigDecimal(), randomBigDecimal()) == false);
						ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_NAME);
						// Reject null floor
						ASSERT(economy.limitDemand(productName, paymentName, null, randomBigDecimal()) == false);
						ASSERT(economy.error() == Economy.Error.INVALID_FLOOR);
						// Reject null ceiling 
						ASSERT(economy.limitDemand(productName, paymentName, randomBigDecimal(), null) == false);
						ASSERT(economy.error() == Economy.Error.INVALID_CEILING);
						
						final UUID product = economy.createProduct(productName, randomBigDecimal()).get();
						
						final UUID paymentUnder = economy.createProduct(paymentName, new BigDecimal(-50)).get();
						ASSERT(economy.createExchange(product, paymentUnder).isEmpty());
						ASSERT(economy.error() == Economy.Error.DEMAND_CHECK_FAILED);
						
						final UUID paymentFloor = economy.createProduct(paymentName, floor).get();
						ASSERT(economy.createExchange(product, paymentFloor).isPresent());
						
						final UUID paymentContains = economy.createProduct(paymentName, new BigDecimal(50)).get();
						ASSERT(economy.createExchange(product, paymentContains).isPresent());
						
						final UUID paymentCeiling = economy.createProduct(paymentName, ceiling).get();
						ASSERT(economy.createExchange(product, paymentCeiling).isPresent());
						
						final UUID paymentOver = economy.createProduct(paymentName, new BigDecimal(150)).get();
						ASSERT(economy.createExchange(product, paymentOver).isEmpty());
						ASSERT(economy.error() == Economy.Error.DEMAND_CHECK_FAILED);
				}
			}
			System.out.println("PASS");
		
			System.out.print("deleteDemandLimit...");
			{
				final Economy economy = economySupplier.get();
				{
					final String productName = randomString();
					final String paymentName = randomString();
					economy.limitDemand(productName, paymentName, randomBigDecimal(), randomBigDecimal());
					ASSERT(economy.deleteDemandLimit(productName, paymentName) == true);
					// Reject delete twice
					ASSERT(economy.deleteDemandLimit(productName, paymentName) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_NAME);
					// Reject null product
					ASSERT(economy.deleteDemandLimit(null, paymentName) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject null payment
					ASSERT(economy.deleteDemandLimit(productName, null) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_NAME);
					// Reject random product
					ASSERT(economy.deleteDemandLimit(randomString(), paymentName) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PRODUCT_NAME);
					// Reject random payment
					ASSERT(economy.deleteDemandLimit(productName, randomString()) == false);
					ASSERT(economy.error() == Economy.Error.INVALID_PAYMENT_NAME);
				}
			}
			System.out.println("PASS");
		}
		catch(final AssertionError ex)
		{
			System.out.println("FAIL");
			ex.printStackTrace();
		}
	}
	
	private static void ASSERT(final boolean expression)
	{
		if(expression == false)
		{
			throw new AssertionError();
		}
	}
	
	private static void FAIL()
	{
		ASSERT(false);
	}
	
	private static int randomInt(final int start, final int end)
	{
		return (int) Math.round(randomDouble((double)start, (double)end));
	}
	
	private static double randomDouble(final double start, final double end)
	{
		final double f = Math.random() / Math.nextDown(1.0);
		return start * (1.0 - f) + end * f;
	}
	
	private static String randomString()
	{
		final int length = randomInt(2, 8);
		final byte[] data = new byte[length];
		for(int i = 0; i < length; i++)
		{
			data[i] = (byte) randomInt(32, 126);
		}
		return new String(data);
	}
	
	private static BigDecimal randomBigDecimal()
	{
		double value = randomDouble(Double.MIN_VALUE, Double.MAX_VALUE);
		return new BigDecimal(String.valueOf(value));
	}

	private static Product randomProduct()
	{
		return new Product(randomString(), randomBigDecimal());
	}
	
	private static Exchange randomExchange(final UUID[] productArray)
	{
		final UUID product = productArray[randomInt(0, productArray.length - 1)];
		final UUID payment = productArray[randomInt(0, productArray.length - 1)];
		return new Exchange(product, payment);
	}
}