package com.brokeroffice.springbootws;

import java.io.*;
import java.net.*;

import com.brokeroffice.springbootws.models.*;
import com.brokeroffice.springbootws.models.mongo_rosca.Mongo_GroupWithdrawalApprovals;
import com.brokeroffice.springbootws.models.mongo_rosca.Mongo_GroupWithdrawalRepository;
import com.google.common.collect.ImmutableList;

import com.google.gson.Gson;
import okhttp3.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.sql.*;
import java.sql.Connection;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

import static com.google.common.base.Predicates.or;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })

@EnableScheduling
public class WhatsAppCrawler {
	@Autowired
	Mongo_GroupWithdrawalRepository mongoGroupWithdrawalRepository;
	@Autowired
	MongoTemplate mongoTemplate;
	public WhatsAppCrawler(Mongo_GroupWithdrawalRepository mongoGroupWithdrawalRepository){
		this.mongoGroupWithdrawalRepository=mongoGroupWithdrawalRepository;
	}

	 ReentrantLock lock = new ReentrantLock();

	int counter = 0;

	public WhatsAppCrawler() throws Exception {
	}

//Mongo_GroupWithdrawalApprovals
public Mongo_GroupWithdrawalApprovals getterGG(String lender_id) throws Exception {
	OkHttpClient client = new OkHttpClient().newBuilder().build();
	MediaType mediaType = MediaType.parse("application/json");

	// Use the lender_id parameter in the request body
	RequestBody body = RequestBody.create(mediaType,
			String.format("{\r\n  \"userId\": \"%s\"\r\n}", lender_id));

	Request request = new Request.Builder()
			.url("http://localhost:8094/v1/api/get_mongo_group_withdrawal")
			.method("POST", body)
			.addHeader("Content-Type", "application/json")
			.build();

	Response response = client.newCall(request).execute();

	if (!response.isSuccessful()) {
		throw new Exception("Request failed with code: " + response.code());
	}

	String responseBody = response.body().string();

	// Use Gson to deserialize the JSON response to your class
	Gson gson = new Gson();
	Mongo_GroupWithdrawalApprovals result = gson.fromJson(responseBody, Mongo_GroupWithdrawalApprovals.class);

	response.close();
	return result;
}



	public static void main(String[] args) throws Exception {
		SpringApplication.run(WhatsAppCrawler.class, args);

		WhatsAppCrawler cv = new WhatsAppCrawler();
	//	cv.groupClearClosedRequests();
		//cv.groupLend();


	}
//	Connection connection = null;
	protected void finalize(Connection connection) throws Throwable
	{
		try { connection.close(); }
		catch (SQLException e) {
			e.printStackTrace();
		}
		super.finalize();
	}

	@Bean
	//public CorsFilter corsFilter(){
		public void corsFilter(){
	//	X-Frame-Options "allow-from *"
		UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
		CorsConfiguration corsConfiguration = new CorsConfiguration();
		corsConfiguration.setAllowCredentials(true);
		corsConfiguration.setAllowedOrigins(Arrays.asList("http://biactutors.co.zw","http://localhost:3000","http://localhost:4200"));
		corsConfiguration.setAllowedHeaders(Arrays.asList("X-Frame-Options","Origin","Access-Control-Allow-Origin",
				"Content-Type","Accept","Jwt-Token","Authorization",
				"Origin,Accept","X-Requested-With","Access-Control-Requested-Method",
				"Access-Control-Request-Headers"));
		corsConfiguration.setExposedHeaders(Arrays.asList("X-Frame-Options","Origin","Access-Control-Allow-Origin",
				"Content-Type","Accept","Jwt-Token","Authorization",
				"Origin,Accept","X-Requested-With","Access-Control-Requested-Method",
				"Access-Control-Request-Headers","filename"));
		corsConfiguration.setAllowedMethods(Arrays.asList("GET","POST","DELETE","PUT","PATCH","OPTIONS"));
		//urlBasedCorsConfigurationSource.registerCorsConfiguration("/**",corsConfiguration);
		urlBasedCorsConfigurationSource.registerCorsConfiguration("allow-from *",corsConfiguration);
		//return new CorsFilter(urlBasedCorsConfigurationSource);
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		final CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(ImmutableList.of("*"));
		configuration.setAllowedMethods(ImmutableList.of("HEAD",
				"GET", "POST", "PUT", "DELETE", "PATCH"));
		// setAllowCredentials(true) is important, otherwise:
		// The value of the 'Access-Control-Allow-Origin' header in the response must not be the wildcard '*' when the request's credentials mode is 'include'.
		configuration.setAllowCredentials(true);
		// setAllowedHeaders is important! Without it, OPTIONS preflight request
		// will fail with 403 Invalid CORS request
		configuration.setAllowedHeaders(ImmutableList.of("Authorization", "Cache-Control", "Content-Type"));
		final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	/*@Scheduled(fixedDelay = 300000)
	public void runEvey1Minutes() {
		System.out.println("1---Current time is:: " + LocalDateTime.now());
	}*/

    static Integer currency = null;
	@Scheduled(fixedDelay = 1000)
	public void deposiCallBackLOAN_DISBURSMENT() throws Exception {
		Connection connection  = Dao.connection();
		int n_num = 1;
		Map<String, String> params = new HashMap<>();

		// Use try-with-resources to ensure Statement and ResultSet are closed
		try (Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery("SELECT * FROM tbl_transaction_request_temp where trantype='LOAN_DISBURSMENT'")) {

			while (resultSet.next()) {
				String clientid = resultSet.getString("clientid");
				int request_id = resultSet.getInt("request_id");
				String ide = resultSet.getString("id_temp");
				String uuid = resultSet.getString("uuid");
				String callback = resultSet.getString("callback_url");
				currency = resultSet.getInt("currency");
				String url = String.valueOf(response(callback));

				for (String param : url.split("&")) {
					String[] keyValue = param.split("=");
					String key = URLDecoder.decode(keyValue[0], "UTF-8");
					String value = URLDecoder.decode(keyValue[1], "UTF-8");
					params.put(key, value);
				}

				if (!params.get("status").equalsIgnoreCase("Sent")) {
					System.out.println("Yes we are not equal: " + params.get("status"));

					if(params.get("status").equalsIgnoreCase("Cancelled")){

					}else{
						// Update the main table of tblTransactionRequest
						String update_sql = "UPDATE tbl_transaction_request SET Reference='" + params.get("paynowreference") +
								"', paynow_Hash='" + params.get("hash") +
								"', paynow_status='" + params.get("status") +
								"', currency='" + currency +
								"' WHERE uuid='" + uuid + "'";

						System.out.println(update_sql);
						statement.executeUpdate(update_sql);


						// Update the main table of tblTransactionRequest
						String update_sql2 = "update loan_request set status='WAITING_APPROVAL', lender_id="+"'"+clientid+"'"+" where id="+request_id;
						statement.executeUpdate(update_sql2);

						// Now delete from tblTransactionRequest_temp
						String delete_sql = "DELETE FROM tbl_transaction_request_temp WHERE uuid='" + uuid + "'";
						statement.executeUpdate(delete_sql);
					}

				}
				System.out.println(n_num + " batch completed");
				n_num++;
			}
		}finally {


			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("deposiCallBackLOAN_DISBURSMENT Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	@Scheduled(fixedDelay = 2000)
	public void deposiCallBackLOAN_REPAYMENT() throws Exception {
		Connection connection  = Dao.connection();
		int n_num = 1;

		// Get connection from DAO

		Statement statement = null;
		ResultSet resultSet = null;

		try {
			//connection = Dao.connection();
			statement = connection.createStatement();
			resultSet = statement.executeQuery("SELECT * FROM tbl_transaction_request_temp where trantype='LOAN_REPAYMENT'");

			while (resultSet.next()) {
				String clientid = resultSet.getString("clientid");
				int request_id = resultSet.getInt("request_id");
				String ide = resultSet.getString("id_temp");
				String uuid = resultSet.getString("uuid");
				String callback = resultSet.getString("callback_url");
				if(callback.isEmpty() || callback.isBlank()){
					continue;
				}
				int currency = resultSet.getInt("currency");
				String url = String.valueOf(response(callback));

				Map<String, String> params = new HashMap<>();
				for (String param : url.split("&")) {
					String[] keyValue = param.split("=");
					String key = URLDecoder.decode(keyValue[0], "UTF-8");
					String value = URLDecoder.decode(keyValue[1], "UTF-8");
					params.put(key, value);
				}

				if (!params.get("status").equals("Sent")) {
					System.out.println("Yes we are not equal: " + params.get("status"));

					// Use PreparedStatement to prevent SQL injection
					String update_sql = "UPDATE tbl_transaction_request SET Reference=?, paynow_Hash=?, paynow_status=?, currency=? WHERE uuid=?";
					try (PreparedStatement pstmt = connection.prepareStatement(update_sql)) {
						pstmt.setString(1, params.get("paynowreference"));
						pstmt.setString(2, params.get("hash"));
						pstmt.setString(3, params.get("status"));
						pstmt.setInt(4, currency);
						pstmt.setString(5, uuid);
						System.out.println("Updating: " + update_sql);
						pstmt.executeUpdate();
					}

					// Update loan_request table
					String update_sql2 = "UPDATE loan_request SET status='REPAYMENT_WAITING_APPROVAL' WHERE id=?";
					try (PreparedStatement pstmt2 = connection.prepareStatement(update_sql2)) {
						pstmt2.setInt(1, request_id);
						pstmt2.executeUpdate();
					}

					// Delete from temp table
					String delete_sql = "DELETE FROM tbl_transaction_request_temp WHERE uuid=?";
					try (PreparedStatement pstmt3 = connection.prepareStatement(delete_sql)) {
						pstmt3.setString(1, uuid);
						pstmt3.executeUpdate();
					}
				}
				System.out.println(n_num + " batch completed");
				n_num++;
			}
		} catch (SQLException e) {
			// Log the exception properly
			e.printStackTrace();
			throw new Exception("Database error in deposiCallBackLOAN_REPAYMENT", e);
		} finally {
			// Close resources in reverse order of creation
			try {
				if (resultSet != null) resultSet.close();

			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (statement != null) statement.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("deposiCallBackLOAN_REPAYMENT Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	@Scheduled(fixedDelay = 2000)
	public void groupDepositCallBack() throws Exception {
		Connection connection  = Dao.connection();
	//	connection = Dao.connection();
		int n_num = 1;
		Map<String, String> params = new HashMap<>();

		// Use try-with-resources to ensure Statement and ResultSet are closed
		try (Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery("SELECT * FROM tbl_group_transaction_request_temp where trantype='DEPOSIT'")) {

			while (resultSet.next()) {
				int clientid = resultSet.getInt("clientid");
				int group_id = resultSet.getInt("group_id");
				String ide = resultSet.getString("id_temp");
				String uuid = resultSet.getString("uuid");
				String callback = resultSet.getString("callback_url");
				currency = resultSet.getInt("currency");
				String url = String.valueOf(response(callback));

				for (String param : url.split("&")) {
					String[] keyValue = param.split("=");
					String key = URLDecoder.decode(keyValue[0], "UTF-8");
					String value = URLDecoder.decode(keyValue[1], "UTF-8");
					params.put(key, value);
				}

				if (!params.get("status").equals("Sent")) {
					System.out.println("Yes we are not equal: " + params.get("status"));

					// Update the main table of tblTransactionRequest
					String update_sql = "UPDATE tbl_group_transaction_request SET Reference='" + params.get("paynowreference") +
							"', paynow_Hash='" + params.get("hash") +
							"', paynow_status='" + params.get("status") +
							"', currency='" + currency +
							"' WHERE uuid='" + uuid + "'";

					System.out.println(update_sql);
					statement.executeUpdate(update_sql);


					// Now delete from tblTransactionRequest_temp
					String delete_sql = "DELETE FROM tbl_group_transaction_request_temp WHERE uuid='" + uuid + "'";
					statement.executeUpdate(delete_sql);
				}
				System.out.println(n_num + " batch completed");
				n_num++;
			}
		}finally {


			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("deposiCallBackLOAN_DISBURSMENT Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	@Scheduled(fixedDelay = 5000)
	public void groupWithdrawCallBack() throws Exception {
		Connection connection  = Dao.connection();
		//connection = Dao.connection();
		int n_num = 1;
		Map<String, String> params = new HashMap<>();

		// Use try-with-resources to ensure Statement and ResultSet are closed
		try (Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery("SELECT * FROM tbl_group_transaction_request_temp where trantype='WITHDRAW' and processed=false ")) {

			while (resultSet.next()) {
				String uuid = resultSet.getString("uuid");
				currency = resultSet.getInt("currency");

				System.out.println("Yes we are not equal: " + params.get("status"));

				// Update the main table of tblTransactionRequest
				String update_sql = "UPDATE tbl_group_transaction_request SET   processed=true ,  Reference='33QW453' WHERE uuid='" + uuid + "'";

				System.out.println(update_sql);
				statement.executeUpdate(update_sql);


				// Now delete from tblTransactionRequest_temp
				String delete_sql = "DELETE FROM tbl_group_transaction_request_temp WHERE uuid='" + uuid + "'";
				statement.executeUpdate(delete_sql);

				System.out.println(n_num + " batch completed");
				n_num++;
			}
		}finally {


			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("deposiCallBackLOAN_DISBURSMENT Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	/*@Async
	@Scheduled(fixedDelay = 1000)
	public void groupLend() throws Exception{
		Statement statement = null;
		ResultSet resultSet = null;
		WhatsAppCrawler xs = new WhatsAppCrawler();

		connection = Dao.connection();
		double v_amount;
		String v_trantype = "Intermediary_DISBURSMENT"; // Initialize v_trantype
		long v_userid;
		String v_loanrequestid = "";
		String v_paynow_status;
		String v_uuid;
		long v_id;

		String sqlGroupFetchLoans = "select status,tenor,amount,total_return_amount,user_id,group_id,lender_id,mongo_id from group_loan_request where repaid_status is null and status='PENDING'\n";

		// ============================================================================================================
		try {
		      statement = connection.createStatement();
			  resultSet = statement.executeQuery(sqlGroupFetchLoans);


			while (resultSet.next()) {
				v_userid = resultSet.getLong("user_id");
				String status = resultSet.getString("status");
				String lender_id = resultSet.getString("lender_id");
				v_loanrequestid = lender_id;
				String mongo_id = resultSet.getString("mongo_id");
				double amount = resultSet.getInt("amount");
				long group_id = resultSet.getInt("group_id");

				if (status.equals("PENDING")) {
					System.out.println("****LENDER_ID*****" + lender_id);
					Mongo_GroupWithdrawalApprovals mongoGroupWithdrawalApprovals1 = xs.getterGG(lender_id);

					if (mongoGroupWithdrawalApprovals1 != null) {
						// ================================================
						long dbMemberCount = 0;
						String sqlDBMemberCount = "select count(*) from public.tblgroup_members where group_id=" + group_id;
						try (Statement statementMembers = connection.createStatement();
							 ResultSet resultSetMembers = statementMembers.executeQuery(sqlDBMemberCount)) {

							while (resultSetMembers.next()) {
								dbMemberCount = resultSetMembers.getLong("count");
							}
						}
						// ================================================
						// FIXED: Changed (3/4) to 0.75 to get proper three-quarters calculation
						//if (1==1){
						System.out.println(mongoGroupWithdrawalApprovals1.getLikedBy().size()+"*==*"+(dbMemberCount * 0.75));
						if ((mongoGroupWithdrawalApprovals1.getLikedBy().size() > (dbMemberCount * 0.75))||((mongoGroupWithdrawalApprovals1.getLikedBy().size()==dbMemberCount-1))) {
							UUID myUUID = UUID.randomUUID();
							v_uuid = myUUID.toString();

							// This condition has been achieved so we can now disburse
							// ====================================================
							String sqlTransDebitDoubleEntry_1 = "INSERT INTO group_trans ("
									+ "debit, credit, userid, tran_type, "
									+ "loan_request_id, cur_date, uuid, timestamp,group_id, forward_status"
									+ ") VALUES ("
									+ "?, 0, "
									+ "?, "
									+ "?, ?, CURRENT_DATE, ?, now(),?, 'PENDING');";

							System.out.println(sqlTransDebitDoubleEntry_1);

							// Use PreparedStatement for parameterized insert
							try (PreparedStatement pstmt = connection.prepareStatement(sqlTransDebitDoubleEntry_1)) {
								// Assuming debit amount is the full amount (parameter 1)
								pstmt.setDouble(1, amount); // Set debit amount
								pstmt.setLong(2, v_userid); // Set debit amount
								pstmt.setString(3, v_trantype); // Set tran_type
								pstmt.setString(4, v_loanrequestid); // Set loan_request_id
								pstmt.setString(5, v_uuid); // Set uuid
								pstmt.setLong(6, group_id); // Set uuid
								pstmt.executeUpdate();
							}
							// ====================================================

							// Divide The amount for the batch lenders
							int likedBySize = mongoGroupWithdrawalApprovals1.getLikedBy().size();
							double dividedAmount = amount / likedBySize;

							// Parameterized insert for credit entries
							String sqlTransCreditDoubleEntry_2 = "INSERT INTO group_trans ("
									+ "debit, credit, userid, tran_type, "
									+ "loan_request_id, cur_date, uuid, timestamp,group_id, forward_status"
									+ ") VALUES ("
									+ "0, ?, ?, ?, ?, CURRENT_DATE, ?, now(),?, 'PENDING');";

							try (PreparedStatement pstmtCredit = connection.prepareStatement(sqlTransCreditDoubleEntry_2)) {
								for (int i = 0; i < likedBySize; i++) {
									pstmtCredit.setDouble(1, dividedAmount); // credit amount
									pstmtCredit.setLong(2, Long.parseLong(mongoGroupWithdrawalApprovals1.getLikedBy().get(i))); // userid
									pstmtCredit.setString(3, v_trantype); // tran_type
									pstmtCredit.setString(4, v_loanrequestid); // loan_request_id
									pstmtCredit.setString(5, v_uuid); // uuid
									pstmtCredit.setLong(6, group_id); // Set uuid
									pstmtCredit.addBatch();
								}
								pstmtCredit.executeBatch(); // Execute all inserts in batch
							}

							//Here is where we update the group_loan_request to WAITING_APPROVAL

							String sqlUpdateGroupLoanRequest = "update group_loan_request set status='WAITING_APPROVAL' where lender_id=?";
							try (PreparedStatement pstmtCredit = connection.prepareStatement(sqlUpdateGroupLoanRequest )) {
								pstmtCredit.setString(1, lender_id);
								pstmtCredit.executeUpdate();
							}
						}
					}
				}

			    //============={Previous Update to Waiting Approval=====================

				//=================================
			}
		}finally {
			// Close resources in reverse order of creation
			try {
				if (resultSet != null) resultSet.close();

			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (statement != null) statement.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("deposiCallBackLOAN_REPAYMENT Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

	}*/
	@Async
	@Scheduled(fixedDelay = 7000)
	public void groupLend() throws Exception {
		// Use try-with-resources for the main connection
		try (Connection connection = Dao.connection();
			 Statement statement = connection.createStatement()) {

			WhatsAppCrawler xs = new WhatsAppCrawler();

			double v_amount;
			String v_trantype = "Intermediary_DISBURSMENT";
			long v_userid;
			String v_loanrequestid = "";
			String v_uuid;

			String sqlGroupFetchLoans = "select status,tenor,amount,total_return_amount,user_id,group_id,lender_id,mongo_id from group_loan_request where repaid_status is null and status='PENDING'\n";

			try (ResultSet resultSet = statement.executeQuery(sqlGroupFetchLoans)) {
				while (resultSet.next()) {
					v_userid = resultSet.getLong("user_id");
					String status = resultSet.getString("status");
					String lender_id = resultSet.getString("lender_id");
					v_loanrequestid = lender_id;
					String mongo_id = resultSet.getString("mongo_id");
					double amount = resultSet.getInt("amount");
					long group_id = resultSet.getInt("group_id");

					if (status.equals("PENDING")) {
						System.out.println("****LENDER_ID*****" + lender_id);
						Mongo_GroupWithdrawalApprovals mongoGroupWithdrawalApprovals1 = xs.getterGG(lender_id);

						if (mongoGroupWithdrawalApprovals1 != null) {
							long dbMemberCount = 0;
							String sqlDBMemberCount = "select count(*) from public.tblgroup_members where group_id=" + group_id;

							// REUSE the same connection
							try (Statement statementMembers = connection.createStatement();
								 ResultSet resultSetMembers = statementMembers.executeQuery(sqlDBMemberCount)) {
								while (resultSetMembers.next()) {
									dbMemberCount = resultSetMembers.getLong("count");
								}
							}

							System.out.println(mongoGroupWithdrawalApprovals1.getLikedBy().size() + "*==*" + (dbMemberCount * 0.75));

							if ((mongoGroupWithdrawalApprovals1.getLikedBy().size() > (dbMemberCount * 0.75)) ||
									((mongoGroupWithdrawalApprovals1.getLikedBy().size() == dbMemberCount - 1))) {

								UUID myUUID = UUID.randomUUID();
								v_uuid = myUUID.toString();

								String sqlTransDebitDoubleEntry_1 = "INSERT INTO group_trans ("
										+ "debit, credit, userid, tran_type, "
										+ "loan_request_id, cur_date, uuid, timestamp,group_id, forward_status"
										+ ") VALUES (?, 0, ?, ?, ?, CURRENT_DATE, ?, now(), ?, 'PENDING');";

								// REUSE the same connection
								try (PreparedStatement pstmt = connection.prepareStatement(sqlTransDebitDoubleEntry_1)) {
									pstmt.setDouble(1, amount);
									pstmt.setLong(2, v_userid);
									pstmt.setString(3, v_trantype);
									pstmt.setString(4, v_loanrequestid);
									pstmt.setString(5, v_uuid);
									pstmt.setLong(6, group_id);
									pstmt.executeUpdate();
								}

								int likedBySize = mongoGroupWithdrawalApprovals1.getLikedBy().size();
								double dividedAmount = amount / likedBySize;

								String sqlTransCreditDoubleEntry_2 = "INSERT INTO group_trans ("
										+ "debit, credit, userid, tran_type, "
										+ "loan_request_id, cur_date, uuid, timestamp,group_id, forward_status"
										+ ") VALUES (0, ?, ?, ?, ?, CURRENT_DATE, ?, now(), ?, 'PENDING');";

								String markTheUseDeposit="update group_trans set loan_request_id=? where tran_type='DEPOSIT'\n" +
										"and userid=? and\n" +
										"id=(select id from group_trans where tran_type='DEPOSIT' and \n" +
										"      loan_request_id is null and userid=? order by  timestamp desc limit 1)";

								// REUSE the same connection
								try (
										PreparedStatement pstmtCredit = connection.prepareStatement(sqlTransCreditDoubleEntry_2);
										PreparedStatement pstmtMarkUsedDeposit = connection.prepareStatement(markTheUseDeposit)

								) {
									for (int i = 0; i < likedBySize; i++) {
										pstmtCredit.setDouble(1, dividedAmount);
										pstmtCredit.setLong(2, Long.parseLong(mongoGroupWithdrawalApprovals1.getLikedBy().get(i)));
										pstmtCredit.setString(3, v_trantype);
										pstmtCredit.setString(4, v_loanrequestid);
										pstmtCredit.setString(5, v_uuid);
										pstmtCredit.setLong(6, group_id);
										pstmtCredit.addBatch();

										pstmtMarkUsedDeposit.setString(1, v_loanrequestid);
										pstmtMarkUsedDeposit.setLong(2, Long.parseLong(mongoGroupWithdrawalApprovals1.getLikedBy().get(i)));
										pstmtMarkUsedDeposit.setLong(3, Long.parseLong(mongoGroupWithdrawalApprovals1.getLikedBy().get(i)));
										pstmtMarkUsedDeposit.addBatch();
									}
									pstmtCredit.executeBatch();
									pstmtMarkUsedDeposit.executeBatch();
								}

								String sqlUpdateGroupLoanRequest = "update group_loan_request set status='WAITING_APPROVAL' where lender_id=?";
								// REUSE the same connection
								try (PreparedStatement pstmtUpdate = connection.prepareStatement(sqlUpdateGroupLoanRequest)) {
									pstmtUpdate.setString(1, lender_id);
									pstmtUpdate.executeUpdate();
								}
							}
						}
					}
				}
			}

			try {
				if (connection != null) {
					// Check if you should close the connection or return it to pool
					// If using connection pooling, use connection.close() to return to pool
					System.out.println("Group Lend Closing Connection=====");
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("Database error in groupLend", e);
		}
	}
	@Scheduled(fixedDelay = 10000)
	public void groupClearClosedRequests(){
		List<GroupCustomLoanRequest>groupCustomLoanRequestList= new ArrayList<>();
        int tracker=0;
		try {
			String sql = "select * from group_loan_request l where l.repaid_status is null and  (l.is_Deleted is null or l.is_Deleted!=false)";

			System.out.println(sql);
			// Use try-with-resources to ensure the Statement and ResultSet are closed
		/*	try (Statement st = Dao.connection().createStatement();
				 ResultSet rs = st.executeQuery(sql)) {*/

			try (Connection connectionxc = Dao.connection();
				 Statement st = connectionxc.createStatement();
				 ResultSet rs = st.executeQuery(sql)) {

				long count = 0; // Initialize the count variable

				while (rs.next()) {
					GroupCustomLoanRequest groupCustomLoanRequest =  new GroupCustomLoanRequest();

					String loan_request_id = rs.getString("lender_id");
					Long group_id = rs.getLong("group_id");
					List<GroupCreditors>groupCreditorsList = new ArrayList<>();


					//============We Create Creditors Object====================================
                  /*  String sqlGetCreditors="select tr.credit,tr.userid,u.username,pr.img_url from group_trans tr \n" +
                            "left outer join  users u on u.user_id=tr.userid\n" +
                            "left join propics pr on pr.userid=tr.userid\n" +
                            "where loan_request_id=? and credit>0";*/

					String sqlGetCreditors="SELECT * FROM get_loan_offset_status(?,?);";

					try (PreparedStatement pstCreditors = Dao.connection().prepareStatement(sqlGetCreditors)) {
						// Set the parameter value
						pstCreditors.setString(1, loan_request_id);
						pstCreditors.setLong(2, group_id);


						try (ResultSet rsCreditors = pstCreditors.executeQuery()) {
							while (rsCreditors.next()) {
								tracker = tracker+1;
								GroupCreditors groupCreditors = new GroupCreditors();
								groupCreditors.setUserId(rsCreditors.getLong("userid"));
								groupCreditors.setUsername(rsCreditors.getString("username"));
								// groupCreditors.setAmount(rsCreditors.getDouble("credit"));
								groupCreditors.setAmount(rsCreditors.getDouble("amount"));
								groupCreditors.setLoanStatus(rsCreditors.getString("loan_status"));
								//groupCreditors.setOffsetDate(DateFormatter.formatDate2(rsCreditors.getString("offset_date")));
								groupCreditors.setImgUrl(rsCreditors.getString("img_url"));
								groupCreditorsList.add(groupCreditors);
							}



						}


						//Check if list has a mix of null and non-null values
						boolean hasMixedNullAndNonNull = groupCreditorsList.stream().anyMatch(x -> x.getLoanStatus() == null);

						if(!hasMixedNullAndNonNull){

							String sqlInsertTrans2="INSERT INTO group_trans2(\n" +
									"    debit,\n" +
									"    credit,\n" +
									"    userid,\n" +
									"    tran_type,\n" +
									"    \"timestamp\",\n" +
									"    cur_date,\n" +
									"    forward_status,\n" +
									"    uuid,\n" +
									"    group_id,\n" +
									"    loan_request_id) \n" +
									"SELECT \n" +
									"    debit,\n" +
									"    credit,\n" +
									"    userid,\n" +
									"    tran_type,\n" +
									"    \"timestamp\",\n" +
									"    cur_date,\n" +
									"    forward_status,\n" +
									"    uuid,\n" +
									"    group_id,\n" +
									"    loan_request_id \n" +
									"FROM group_trans where loan_request_id=?;";

							//=============================================

							try (Connection connection = Dao.connection();
								 PreparedStatement statement = connection.prepareStatement(sqlInsertTrans2)) {

								 statement.setString(1,loan_request_id);

								int rowsAffected = statement.executeUpdate();

								if(rowsAffected>0){

									String updateGroupLoanRequests = "update group_loan_request set repaid_status=1 where lender_id=?";
									//================================
									try (Connection connection_update = Dao.connection();
										 PreparedStatement statement_update = connection_update.prepareStatement(updateGroupLoanRequests)) {

										statement_update.setString(1, loan_request_id);

										int rowsAffectedGRequests = statement_update.executeUpdate();

										if(rowsAffectedGRequests>0){

											//==================================


											String deleteTrans = "update group_trans set clear_closed=true where loan_request_id=?";
											//================================
											try (Connection connection_d = Dao.connection();
												 PreparedStatement statement_d = connection_d.prepareStatement(deleteTrans)) {

												statement_d.setString(1, loan_request_id);

												int rowsAffected3 = statement_d.executeUpdate();
											}
											//==================================

										}
									}

								}
							}
							//==========================================
						}
					} catch (Exception ex) {
						System.out.println("Group Creditors " + ex.getMessage());
					}

					//=====================We Create Creditors Object Ends==========================
				}
				// groupCreditorsList.clear();
				System.out.println("Count: " + count); // Print the count for debugging
			}

		} catch (Exception ex) {
			System.out.println("Group_Requests_api_333_An error occurred: " + ex.getMessage()); // Handle the exception
		}
	}

	@Scheduled(fixedDelay = 120000)
	public void groupDeleteClearClosedRequests() throws Exception {
			String updateGroupLoanRequests = "delete from group_trans where  clear_closed=?";
			//================================
			try (Connection connection_update = Dao.connection();
				 PreparedStatement statement_update = connection_update.prepareStatement(updateGroupLoanRequests)) {

				statement_update.setBoolean(1, true);

				int rowsAffectedGRequests = statement_update.executeUpdate();

				if(rowsAffectedGRequests>0){

				}
			}
	}
	public  StringBuilder response(String url) throws IOException {
		//String url = "https://www.paynow.co.zw/Interface/CheckPayment/?guid=c9bd9940-b6f3-471b-853d-16f2d5e0734c";

		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setRequestMethod("GET");

		int responseCode = con.getResponseCode();
		System.out.println("Response Code: " + responseCode);

		BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuilder response = new StringBuilder();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();

		//System.out.println("Response Body: " + response.toString());
		return response;
	}
	public  static StringBuilder response2(String url) throws IOException {
		//String url = "https://www.paynow.co.zw/Interface/CheckPayment/?guid=c9bd9940-b6f3-471b-853d-16f2d5e0734c";

		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setRequestMethod("GET");

		int responseCode = con.getResponseCode();
		System.out.println("Response Code: " + responseCode);

		BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuilder response = new StringBuilder();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();

		//System.out.println("Response Body: " + response.toString());
		return response;
	}


}




