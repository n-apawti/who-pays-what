/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import commons.Quote;
import commons.finance.Expense;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;


@SuppressWarnings("ALL")

public class ServerUtils {


	private Client client;
	private  ServerConfig config;
	//private StompSession session;

	/**
	 * Method to get quotes the hard way
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	public void getQuotesTheHardWay() throws IOException, URISyntaxException {
//		var url = new URI("http://localhost:8080/api/quotes").toURL();
//		var is = url.openConnection().getInputStream();
//		var br = new BufferedReader(new InputStreamReader(is));
//		String line;
//		while ((line = br.readLine()) != null) {
//			System.out.println(line);
//		}
	}

	public ServerUtils(Client client, ServerConfig config) {
		this.client = client;
		this.config = config;
	}

	/**
	 * Method to get quotes
	 * @return list of quotes
	 */
	public List<Quote> getQuotes() {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target("http://"+config.getServer()).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.get(new GenericType<List<Quote>>() {});
	}
	/**
	 * Method to add a quote
	 * @param quote
	 * @return quote object
	 */
	public Quote addQuote(Quote quote) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target("http://"+config.getServer()).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(quote, APPLICATION_JSON), Quote.class);
	}

	/**
	 *
	 * Method to get quotes
	 * @return list of quotes
	 */
	public List<Event> getEvents() {
		return client //
				.target("http://"+config.getServer()).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.get(new GenericType<List<Event>>() {});
	}

	public Event addEvent(Event event) {
		return client //
				.target("http://"+config.getServer()).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(event, APPLICATION_JSON), Event.class);
	}

	public Response removeEvent(String eventCode) {
		return client
				.target("http://"+config.getServer())
				.path("api/events/" + eventCode)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.delete();
	}

	public Event getEvent(String eventCode) {
		var res =  client
				.target("http://"+config.getServer())
				.path("api/events/" + eventCode)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Response.class);

		if(res.getStatus()== 204) {
			return null;
		}
		return res.readEntity(new GenericType<Event>() {});

	}

	public Event updateEvent(String eventCode, Event updatedEvent) {
		var res = client
				.target("http://"+config.getServer())
				.path("api/events/" + eventCode)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.put(Entity.entity(updatedEvent, APPLICATION_JSON), Response.class);


		if(res.getStatus()== 204) {
			System.out.println("Event not found");
			return null;
		}
		if(res.getStatus() == 400) {
			System.out.println("Bad request");
			return null;
		}
		if(res.getStatus() == 404){
			System.out.println("Not found");
			return null;
		}

			return res.readEntity(Event.class);

	}

	public Participant addParticipant(String eventCode, Participant participant) {
		return client //
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/participants") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(participant, APPLICATION_JSON), Participant.class);
	}
	public Participant updateParticipant(String eventCode,long participantId, Participant participant) {
		return client//
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.put(Entity.entity(participant, APPLICATION_JSON), Participant.class);
	}
	public Participant removeParticipant(String eventCode, long participantId) {
		return client //
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.delete(Participant.class);
	}

	public Expense addExpense(String eventCode, Expense expense) {
		return client
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/expenses")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.post(Entity.entity(expense, APPLICATION_JSON), Expense.class);
	}

	public Expense editExpense(String eventCode, long expenseId, Expense updatedExpense) {
		return client
				.target("http://" + config.getServer()).path("api/events/"+eventCode+"/expenses/"+expenseId)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.put(Entity.entity(updatedExpense, APPLICATION_JSON), Expense.class);
	}

	public Response deleteExpense(String eventCode, long expenseId) {
		return client
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/expenses/"+expenseId)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.delete();
	}

	public double USDToEUR() {
		return client
				.target("http://"+config.getServer())
				.path("exchange/usd")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double CHFToEUR() {
		return client
				.target("http://"+config.getServer())
				.path("exchange/chf")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double USDtoEURbyDate(String date){
		return client
				.target("http://"+config.getServer())
				.path("exchange/usd/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double CHFtoEURbyDate(String date){
		return client
				.target("http://"+config.getServer())
				.path("exchange/chf/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public String getPassword(){
		return client.target("http://"+config.getServer())
				.path("api/password")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(String.class);
	}
	private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

	public void registerForUpdate(Consumer<String> consumer, String eventCode) {
		EXEC.submit(() ->{

			while (!Thread.interrupted()) {
				var res = client.target("http://"+config.getServer())
						.path("api/events/" + eventCode + "/updates")
						.request(APPLICATION_JSON)
						.accept(APPLICATION_JSON)
						.get(Response.class);
				if (res.getStatus() == 204) {
					continue;
				}
				var inviteCode = res.readEntity(String.class);
				consumer.accept(inviteCode);
			}
		});

	}

	public void stopUpdates() {
		EXEC.shutdownNow();
	}




	private StompSession session = connect("ws://localhost:8080/websocket");

	private StompSession connect(String url){
		var client = new StandardWebSocketClient();
		var stomp = new WebSocketStompClient(client);
		MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
		ObjectMapper mapper = JsonMapper.builder()
				.addModule(new JavaTimeModule())
				.build();
		converter.setObjectMapper(mapper);
		stomp.setMessageConverter(converter);

		try{
			return stomp.connect(url, new StompSessionHandlerAdapter() {}).get();
		} catch (InterruptedException e){
			Thread.currentThread().interrupt();
		} catch (ExecutionException e){
			throw new RuntimeException(e);
		}
		throw new IllegalStateException();
	}

	public <T> void registerWebSocketUpdate(String destination, Class<T> type, Consumer<T> consumer){
		session.subscribe(destination, new StompFrameHandler() {
			@Override
			public Type getPayloadType(StompHeaders headers) {
				return type;
			}

			@Override
			public void handleFrame(StompHeaders headers, Object payload) {
				consumer.accept((T) payload);
			}
		});
	}

	public void send(String url, Object o){
		session.send(url, o);
	}
}