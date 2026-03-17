package com.example.courseplatform.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.courseplatform.R;
import com.example.courseplatform.fragments.HomeFragment;
import com.example.courseplatform.fragments.LearningFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainStudentActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;

    HomeFragment homeFragment = new HomeFragment();
    LearningFragment learningFragment = new LearningFragment();

    Fragment activeFragment = homeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_student);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Add both fragments once
        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragmentContainer, learningFragment)
                .hide(learningFragment)
                .commit();

        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragmentContainer, homeFragment)
                .commit();

        activeFragment = homeFragment;

        bottomNavigation.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_home) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .hide(activeFragment)
                        .show(homeFragment)
                        .commit();

                activeFragment = homeFragment;
                return true;
            }

            if (item.getItemId() == R.id.nav_learning) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .hide(activeFragment)
                        .show(learningFragment)
                        .commit();

                activeFragment = learningFragment;
                return true;
            }

            return false;
        });
    }
}