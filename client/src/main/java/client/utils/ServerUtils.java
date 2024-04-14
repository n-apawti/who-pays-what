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

import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;


@SuppressWarnings("ALL")

public class ServerUtils {


	private Client client;
	private  ServerConfig config;
	private StompSession session;
	//private StompSession session;

	/**
	 * Method to get quotes the hard way
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	public void getQuotesTheHardWay() throws IOException, URISyntaxException {
	}

	/**
	 * Constructor for the ServerUtils
	 * @param client Client object
	 * @param config ServerConfig object
	 */
	public ServerUtils(Client client, ServerConfig config) {
		this.client = client;
		this.config = config;
	}


	/**
	 *
	 * Method to get event
	 * @return list of events
	 */
	public List<Event> getEvents() {
		return client //
				.target("http://"+config.getServer()).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.get(new GenericType<List<Event>>() {});
	}

	/**
	 * Method to add event
	 * @param event Event object
	 * @return the event
	 */
	public Event addEvent(Event event) {
		return client //
				.target("http://"+config.getServer()).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(event, APPLICATION_JSON), Event.class);
	}

	/**
	 * Method to remove event
	 * @param eventCode event code
	 * @return the response
	 */
	public Response removeEvent(String eventCode) {
		return client
				.target("http://"+config.getServer())
				.path("api/events/" + eventCode)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.delete();
	}

	/**
	 * Method to get the server config
	 * @return the server config
	 */
	public ServerConfig getConfig() {
		return config;
	}

	/**
	 *  GET THE EVENT
	 * @param eventCode event code
	 * @return the event
	 */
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
	/**
	 * Method to update the event
	 * @param eventCode event code
	 * @param updatedEvent updated event
	 * @return the event
	 */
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

	/**
	 * Method to add participant
	 * @param eventCode event code
	 * @param participant participant
	 * @return the participant
	 */
	public Participant addParticipant(String eventCode, Participant participant) {
		return client //
				.target("http://"+config.getServer()).
				path("api/events/"+eventCode+"/participants") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(participant,
						APPLICATION_JSON), Participant.class);
	}

	/**
	 * Method to update the participants
	 * @param eventCode event code
	 * @param participantId participant id
	 * @param participant participant
	 * @return the participant
	 */
	public Participant updateParticipant(
			String eventCode, long participantId, Participant participant) {
		return client//
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.put(Entity.entity(participant,
						APPLICATION_JSON), Participant.class);
	}
	/**
	 * Method to remove the participant
	 * @param eventCode event code
	 * @param participantId participant id
	 * @return the participant
	 */
	public Participant removeParticipant(String eventCode, long participantId) {
		return client //
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.delete(Participant.class);
	}

	/**
	 * Method to add expense
	 * @param eventCode event code
	 * @param expense expense
	 * @return the expense
	 */
	public Expense addExpense(String eventCode, Expense expense) {
		return client
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/expenses")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.post(Entity.entity(expense, APPLICATION_JSON), Expense.class);
	}
	/**
	 * Method to edit expense
	 * @param eventCode event code
	 * @param expenseId expense id
	 * @param updatedExpense updated expense
	 * @return the expense
	 */
	public Expense editExpense(String eventCode, long expenseId, Expense updatedExpense) {
		return client
				.target("http://" + config.getServer()).path("api/events/"+eventCode+"/expenses/"+expenseId)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.put(Entity.entity(updatedExpense,APPLICATION_JSON), Expense.class);
	}
	/**
	 * Method to delete expense
	 * @param eventCode event code
	 * @param expenseId expense id
	 * @return the response
	 */
	public Response deleteExpense(String eventCode, long expenseId) {
		return client
				.target("http://"+config.getServer()).path("api/events/"+eventCode+"/expenses/"+expenseId)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.delete();
	}

	/**
	 * Method to conver to euro from usd
	 * @return the conversion
	 */
	public double uSDToEUR() {
		return client
				.target("http://"+config.getServer())
				.path("exchange/usd")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}
	/**
	 * Method to convert to euro from chf
	 * @return the conversion
	 */
	public double cHFToEUR() {
		return client
				.target("http://"+config.getServer())
				.path("exchange/chf")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}
	/**
	 * Method to convert to euro from usd by date
	 * @param date date
	 * @return the conversion
	 */
	public double uSDtoEURbyDate(String date){
		return client
				.target("http://"+config.getServer())
				.path("exchange/usd/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}
	/**
	 * Method to convert to euro from chf by date
	 * @param date date
	 * @return the conversion
	 */
	public double cHFtoEURbyDate(String date){
		return client
				.target("http://"+config.getServer())
				.path("exchange/chf/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}
	/**
	 * Method to get the password
	 * @return the password
	 */
	public String getPassword(){
		return client.target("http://"+config.getServer())
				.path("api/password")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(String.class);
	}
	private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
	/**
	 * Method to register for update
	 * @param consumer consumer
	 * @param eventCode event code
	 */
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
	/**
	 * Method to stop updates
	 */
	public void stopUpdates() {
		EXEC.shutdownNow();
	}



	private StompSession connect(String url){
		var client = new StandardWebSocketClient();
		var stomp = new WebSocketStompClient(client);
		stomp.setMessageConverter(new MappingJackson2MessageConverter());

		try{
			return stomp.connect(url, new StompSessionHandlerAdapter() {}).get();
		} catch (InterruptedException e){
			Thread.currentThread().interrupt();
			System.out.println("Interrupted check for bugs");
		} catch (ExecutionException e){
			throw new RuntimeException(e);
		}
		throw new IllegalStateException();
	}
	/**
	 * Method to register expense updates
	 * @param destination destination
	 * @param type type
	 * @param consumer consumer
	 * @param <T> type
	 */
	public <T> void registerExpenseUpdates(String destination, Class<T> type, Consumer<T> consumer){
		if(session == null){
			session = connect("ws://"+config.getServer()+"/websocket");
		}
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
	/**
	 * Method to register event updates
	 * @param destination destination
	 * @param type type
	 * @param consumer consumer
	 * @param <T> type
	 */
	public <T> void registerEventUpdates(String destination, Class<T> type, Consumer<T> consumer){
		if(session == null){
			session = connect("ws://"+config.getServer()+"/websocket");
		}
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
}