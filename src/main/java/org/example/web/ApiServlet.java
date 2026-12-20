package org.example.web;

import com.google.gson.*;
import org.example.controller.ClientController;
import org.example.controller.DeviceController;
import org.example.controller.RepairOrderController;
import org.example.entities.*;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;

/** HTTP REST endpoints for the repair-service application. */
public class ApiServlet extends HttpServlet {
    private final ClientController clients = new ClientController();
    private final DeviceController devices = new DeviceController();
    private final RepairOrderController orders = new RepairOrderController();

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override public JsonElement serialize(LocalDateTime value, Type type, JsonSerializationContext context) {
                    return value == null ? JsonNull.INSTANCE : new JsonPrimitive(value.toString());
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override public LocalDateTime deserialize(JsonElement json, Type type, JsonDeserializationContext context)
                        throws JsonParseException {
                    return json == null || json.isJsonNull() ? null : LocalDateTime.parse(json.getAsString());
                }
            }).create();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle("GET", req, resp);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle("POST", req, resp);
    }
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle("PUT", req, resp);
    }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle("DELETE", req, resp);
    }

    private void handle(String method, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) { send(resp, 200, message("Repair Service API is running")); return; }
        String[] p = path.substring(1).split("/");
        try {
            Object result;
            int status = 200;

            if ("clients".equals(p[0])) {
                if (p.length == 1 && "GET".equals(method)) result = clients.getAllClients();
                else if (p.length == 1 && "POST".equals(method)) {
                    JsonObject b = body(req);
                    result = clients.createClient(str(b,"fullName"), str(b,"phone"), optStr(b,"email")); status = 201;
                } else if (p.length == 2 && "GET".equals(method)) {
                    Client c = clients.getClientById(integer(p[1])); if (c == null) { send(resp,404,message("Client not found")); return; } result = c;
                } else if (p.length == 2 && "PUT".equals(method)) {
                    JsonObject b=body(req); boolean ok=clients.updateClient(integer(p[1]),optStr(b,"fullName"),optStr(b,"phone"),optStr(b,"email"));
                    if(!ok){send(resp,404,message("Client not found"));return;} result=message("Client updated");
                } else if (p.length == 2 && "DELETE".equals(method)) {
                    if(!clients.deleteClient(integer(p[1]))){send(resp,404,message("Client not found"));return;} result=message("Client deleted");
                } else if (p.length == 3 && "phone".equals(p[1]) && "GET".equals(method)) {
                    Client c=clients.getClientByPhone(p[2]); if(c==null){send(resp,404,message("Client not found"));return;} result=c;
                } else if (p.length == 3 && "search".equals(p[1]) && "GET".equals(method)) result=clients.searchClientsByName(p[2]);
                else { send(resp,405,message("Method or route not supported")); return; }

            } else if ("devices".equals(p[0])) {
                if (p.length == 1 && "GET".equals(method)) result=devices.getAllDevices();
                else if (p.length == 1 && "POST".equals(method)) {
                    JsonObject b=body(req); result=devices.registerDevice(requiredInt(b,"clientId"),str(b,"deviceType"),str(b,"brand"),str(b,"model"),optStr(b,"serialNumber")); status=201;
                } else if (p.length == 2 && "GET".equals(method)) {
                    Device d=devices.getDeviceById(integer(p[1])); if(d==null){send(resp,404,message("Device not found"));return;} result=d;
                } else if (p.length == 2 && "DELETE".equals(method)) {
                    if(!devices.deleteDevice(integer(p[1]))){send(resp,404,message("Device not found"));return;} result=message("Device deleted");
                } else if (p.length == 3 && "client".equals(p[1]) && "GET".equals(method)) result=devices.getDevicesByClientId(integer(p[2]));
                else if (p.length == 3 && "serial".equals(p[1]) && "GET".equals(method)) {
                    Device d=devices.getDeviceBySerialNumber(p[2]); if(d==null){send(resp,404,message("Device not found"));return;} result=d;
                } else { send(resp,405,message("Method or route not supported")); return; }

            } else if ("orders".equals(p[0])) {
                if (p.length == 1 && "GET".equals(method)) result=orders.getAllOrders();
                else if (p.length == 1 && "POST".equals(method)) {
                    JsonObject b=body(req); result=orders.createOrder(requiredInt(b,"deviceId"),str(b,"problemDescription"),optStr(b,"technicianName")); status=201;
                } else if (p.length == 2 && "GET".equals(method)) {
                    RepairOrder o=orders.getOrderById(integer(p[1])); if(o==null){send(resp,404,message("Order not found"));return;} result=o;
                } else if (p.length == 2 && "DELETE".equals(method)) {
                    if(!orders.deleteOrder(integer(p[1]))){send(resp,404,message("Order not found"));return;} result=message("Order deleted");
                } else if (p.length == 3 && "status".equals(p[1]) && "GET".equals(method)) result=orders.getOrdersByStatus(OrderStatus.valueOf(p[2].toUpperCase()));
                else if (p.length == 3 && "device".equals(p[1]) && "GET".equals(method)) result=orders.getOrdersByDeviceId(integer(p[2]));
                else if (p.length == 3 && "details".equals(p[1]) && "GET".equals(method)) result=message(orders.getFullOrderDetails(integer(p[2])));
                else if (p.length == 3 && "status".equals(p[2]) && "PUT".equals(method)) {
                    JsonObject b=body(req); boolean ok=orders.updateStatus(integer(p[1]),OrderStatus.valueOf(str(b,"status").toUpperCase()));
                    if(!ok){send(resp,404,message("Order not found or status missing"));return;} result=message("Order status updated");
                } else if (p.length == 3 && "cost".equals(p[2]) && "PUT".equals(method)) {
                    JsonObject b=body(req); boolean ok=orders.updateCost(integer(p[1]),requiredDouble(b,"cost"));
                    if(!ok){send(resp,404,message("Order not found"));return;} result=message("Order cost updated");
                } else if (p.length == 3 && "technician".equals(p[2]) && "PUT".equals(method)) {
                    JsonObject b=body(req); boolean ok=orders.assignTechnician(integer(p[1]),optStr(b,"technicianName"));
                    if(!ok){send(resp,404,message("Order not found"));return;} result=message("Technician assigned");
                } else { send(resp,405,message("Method or route not supported")); return; }
            } else { send(resp,404,message("Unknown API route")); return; }
            send(resp,status,result);
        } catch (IllegalArgumentException | JsonParseException ex) {
            send(resp,400,message(ex.getMessage()==null?"Invalid request":ex.getMessage()));
        } catch (Exception ex) {
            send(resp,500,message("Internal server error"));
            getServletContext().log("REST API failure",ex);
        }
    }

    private JsonObject body(HttpServletRequest req) throws IOException {
        JsonElement element=JsonParser.parseReader(req.getReader());
        if(element==null || !element.isJsonObject()) throw new IllegalArgumentException("JSON object expected");
        return element.getAsJsonObject();
    }
    private String str(JsonObject b,String key) {
        if(!b.has(key)||b.get(key).isJsonNull()) throw new IllegalArgumentException("Required field: "+key);
        return b.get(key).getAsString();
    }
    private String optStr(JsonObject b,String key) { return !b.has(key)||b.get(key).isJsonNull()?null:b.get(key).getAsString(); }
    private int requiredInt(JsonObject b,String key) { try{return Integer.parseInt(str(b,key));}catch(NumberFormatException e){throw new IllegalArgumentException("Field "+key+" must be an integer");} }
    private double requiredDouble(JsonObject b,String key) { try{return Double.parseDouble(str(b,key));}catch(NumberFormatException e){throw new IllegalArgumentException("Field "+key+" must be numeric");} }
    private int integer(String value) { try{return Integer.parseInt(value);}catch(NumberFormatException e){throw new IllegalArgumentException("ID must be an integer");} }
    private JsonObject message(String value) { JsonObject o=new JsonObject();o.addProperty("message",value);return o; }
    private void send(HttpServletResponse resp,int status,Object value) throws IOException { resp.setStatus(status);resp.getWriter().write(gson.toJson(value)); }
}