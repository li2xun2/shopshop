package cn.com.wucheer.yicheng.module.system.enums.DataSource;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 连接不同的sqlserver 库并进行sql查询
 * @author admin
 *
 */
@Service
public class JDBCUtil {

    public static void main(String[] args) {
//		String dbName = "U8CLOUD";
//		String sql = "select user_code,user_name from sm_user ";
//		JDBCUtil.queryBySQLZj(dbName,sql);
    }

    @Value("${spring.datasource.url:jdbc:sqlserver://61.240.140.183:15143;databaseName=XSU9C2022_Data;encrypt=false;trustServerCertificate=true}")
    private String dbURL;
    
    @Value("${spring.datasource.username:sa}")
    private String userName;
    
    @Value("${spring.datasource.password:S1@#x23*dnata}")
    private String userPwd;
    
    @Value("${spring.datasource.driver-class-name:com.microsoft.sqlserver.jdbc.SQLServerDriver}")
    private String driverName;

    /**
     * 对指定的库实例进行sql查询
     * @param
     * @param sql
     * @return
     */
    public List<Map<String, Object>> queryDataBySQL(String sql){
        List<Map<String, Object>> ret = new ArrayList<Map<String,Object>>();
        try (Connection connect = DriverManager.getConnection(dbURL, userName, userPwd);
             Statement stmt = connect.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ret = resultSetToListMap(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Database query failed", e);
        }
        return ret;
    }

    /**
     * 对指定的库实例进行sql修改

     * @return
     * @throws SQLException
     */
    public String updataBySQLZj(List<String> sqllist) throws SQLException{
//		List<Map<String, Object>> ret = new ArrayList<Map<String,Object>>();
        String rsMsg = "本次修改数据：";
        try (Connection connect = DriverManager.getConnection(dbURL, userName, userPwd);
             Statement stmt = connect.createStatement()) {
            connect.setAutoCommit(false);
            for (int i = 0; i < sqllist.size(); i++)
            {
                String sql = sqllist.get(i);
//				System.out.println("Update : "+sql);
//				rs = stmt.executeUpdate(sql);
                stmt.addBatch(sql);
            }
            int[] rs = stmt.executeBatch();
            connect.commit();
            int SumRs = 0;
            for (int i = 0; i < rs.length; i++)
            {
                if(rs[i] == -1)
                {
                    System.out.println("有内容未修改成功，修改sql为：" + sqllist.get(i));
                }
                else
                {
                    SumRs += rs[i];
                }
            }
//			ret = resultSetToListMap(rs);
            rsMsg += SumRs + "条";
        }
        return rsMsg;
    }


    public List<Map<String, Object>> resultSetToListMap(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        ResultSetMetaData md = rs.getMetaData();
        int columns = md.getColumnCount();
        while (rs.next()) {
            Map<String, Object> row = new HashMap<String, Object>(columns);
            for (int i = 1; i <= columns; ++i) {
//	        	System.out.println(md.getColumnName(i)+":"+rs.getObject(i));
                row.put(md.getColumnName(i), rs.getObject(i));
            }
            list.add(row);
        }
        return list;
    }

}
