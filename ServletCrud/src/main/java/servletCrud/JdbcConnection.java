	package servletCrud;
	
	import java.io.BufferedReader;
import java.io.IOException;
	import javax.servlet.ServletException;
	import javax.servlet.annotation.WebServlet;
	import javax.servlet.http.HttpServlet;
	import javax.servlet.http.HttpServletRequest;
	import javax.servlet.http.HttpServletResponse;

import org.json.JSONArray;
import org.json.JSONObject; 
import java.sql.*;
	/**
	 * Servlet implementation class JdbcConnection
	 */
	@WebServlet("/JdbcConnection")
	public class JdbcConnection extends HttpServlet {
		private static final long serialVersionUID = 1L;
	      
		String url = "jdbc:mysql://localhost:3306/serveltJdbc";
		final String  user_name="root";
		final String password="1234";
	
		private Connection getConnection() throws SQLException
		{
			try
			{
				Class.forName("com.mysql.cj.jdbc.Driver");
			}
			catch(ClassNotFoundException e)
			{
				throw new SQLException("MySQL server error",e);
			}
			return DriverManager.getConnection(url,user_name,password);
		}
	    
	    public JdbcConnection() {
	        super();
	        // TODO Auto-generated constructor stub
	    }
	
		protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
			response.setContentType("application/json");
			JSONArray arr = new JSONArray();
			
			try(Connection con=getConnection();
			Statement stm = con.createStatement();
			ResultSet rs = stm.executeQuery("SELECT * FROM user"))
			{
				while(rs.next())
				{
					JSONObject obj = new JSONObject();
					obj.put("id", rs.getInt("id"));
					obj.put("name", rs.getString("name"));
					obj.put("place", rs.getString("place"));
					
					arr.put(obj);
				}
				response.setStatus(200);
				response.getWriter().print(arr.toString());
			}
			catch(SQLException e)
			{
				response.setStatus(500);
				 JSONObject error = new JSONObject();
			        error.put("error", e.getMessage());
			        response.getWriter().print(error.toString());
				return;
			}
		}
	
		protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
			
		    response.setContentType("text/plain");

	        // Read JSON body
	        StringBuilder jsonBuffer = new StringBuilder();
	        String line;
	        try (BufferedReader reader = request.getReader()) {
	            while ((line = reader.readLine()) != null) {
	                jsonBuffer.append(line);
	            }
	        }

	        try {
	            JSONObject json = new JSONObject(jsonBuffer.toString());
	            String name = json.getString("name");
	            String place = json.getString("place");

	            if (name == null || place == null || name.isEmpty() || place.isEmpty()) {
	                response.setStatus(400);
	                response.getWriter().println("Missing name or place");
	                return;
	            }
			
	            try (Connection con = getConnection();
	            	     PreparedStatement ps = con.prepareStatement("INSERT INTO user(name,place) VALUES(?, ?)")) {
	            	    
	            	    ps.setString(1, name);
	            	    ps.setString(2, place);
	            	    ps.executeUpdate();
	            	    
	            	    response.setStatus(200);
	            	    response.getWriter().print("Insert");

	            	} catch(SQLException e) {
	            	    e.printStackTrace();
	            	    response.setStatus(500);
	            	    response.getWriter().print("Error: " + e.getMessage());
	            	}
		}  catch (Exception e) {
            response.setStatus(400);
            response.getWriter().println("Invalid JSON: " + e.getMessage());
		}
	}
		protected void doDelete(HttpServletRequest request,HttpServletResponse response)throws ServletException,IOException{
			String idParam=request.getParameter("id");
			if(idParam ==null)
			{
				response.setStatus(400);
				response.getWriter().print("{\"error\":\"Missing id\"}");
				return;
			}
			
			try(Connection con = getConnection();
				PreparedStatement ps=con.prepareStatement("DELETE FROM user WHERE id=?"))
			{
				ps.setInt(1, Integer.parseInt(idParam));
				int delete= ps.executeUpdate();
				if(delete==0)
				{
					response.setStatus(400);
					response.getWriter().print("{\\\"status\\\":\\\"not found\\\"}");
				}
				else
				{
					response.getWriter().print("{\"status\":\"deleted\"}");
				}
				
			}catch(SQLException e)
			{
				response.setStatus(500);
				response.getWriter().print("{\"error\":\"" + e.getMessage() + "\"}");
			}
		}
	}
