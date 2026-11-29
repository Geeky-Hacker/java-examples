package com.geekyhacker.quarkus;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("/orders")
public class OrderResource {

    @Inject
    OrderProducer producer;

    @POST
    @Path("/{id}")
    public Response place(@PathParam("id") String id) {
        producer.send(id);
        return Response.accepted().build();
    }
}
