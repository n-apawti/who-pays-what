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
import commons.Quote;
import commons.finance.Expense;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;


@SuppressWarnings("ALL")
public class ServerUtils {
	private static final String SERVER = "http://localhost:8080/";

	/**
	 * Method to get quotes the hard way
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	public void getQuotesTheHardWay() throws IOException, URISyntaxException {
		var url = new URI("http://localhost:8080/api/quotes").toURL();
		var is = url.openConnection().getInputStream();
		var br = new BufferedReader(new InputStreamReader(is));
		String line;
		while ((line = br.readLine()) != null) {
			System.out.println(line);
		}
	}

	/**
	 * Method to get quotes
	 * @return list of quotes
	 */
	public List<Quote> getQuotes() {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/quotes") //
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
				.target(SERVER).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(quote, APPLICATION_JSON), Quote.class);
	}

	/**
	 * Method to get quotes
	 * @return list of quotes
	 */
	public List<Event> getEvents() {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.get(new GenericType<List<Event>>() {});
	}

	public Event addEvent(Event event) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/events") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(event, APPLICATION_JSON), Event.class);
	}

	public Response removeEvent(String eventCode) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/events/" + eventCode)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.delete();
	}

	public Event getEvent(String eventCode) {
//		return ClientBuilder.newClient(new ClientConfig())
//				.target(SERVER).path("api/events/"+eventCode)
//				.request(APPLICATION_JSON)
//				.accept(APPLICATION_JSON)
//				.get(new GenericType<Event>() {});
		var res =  ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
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
		var res = ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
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
		try {
			return res.readEntity(Event.class);
		} catch (Exception e) {
			Throwable cause = e.getCause();
			cause.printStackTrace();
			// Handle the exception or rethrow it as needed
			return null; // or throw new YourCustomException(cause);
		}
	}

	public Participant addParticipant(String eventCode, Participant participant) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/events/"+eventCode+"/participants") //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.post(Entity.entity(participant, APPLICATION_JSON), Participant.class);
	}
	public Participant updateParticipant(String eventCode,long participantId, Participant participant) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.put(Entity.entity(participant, APPLICATION_JSON), Participant.class);
	}
	public Participant removeParticipant(String eventCode, long participantId) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/events/"+eventCode+"/participants/"+participantId) //
				.request(APPLICATION_JSON) //
				.accept(APPLICATION_JSON) //
				.delete(Participant.class);
	}

	public Expense addExpense(String eventCode, Expense expense) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER).path("api/events/"+eventCode+"/expenses")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.post(Entity.entity(expense, APPLICATION_JSON), Expense.class);
	}

	public double USDToEUR() {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("exchange/usd")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double CHFToEUR() {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("exchange/chf")
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double USDtoEURbyDate(LocalDate date){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("exchange/usd/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}

	public double CHFtoEURbyDate(LocalDate date){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("exchange/chf/"+date)
				.request(APPLICATION_JSON)
				.accept(APPLICATION_JSON)
				.get(Double.class);
	}
}