package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

abstract class Literature {
    private int collectionID; // this will be used to reference an item in the colllection
    private String title;

}
