package com.example.icedepartment.model

data class ResearchProject(
    val id: String = "",
    val userId: String = "",
    val type: String = "", // Journal Article, Conference Paper, Project
    val category: String = "", // Q1/Q2/Q3/Q4/Others/Software/Hardware
    val title: String = "",
    val description: String = "",
    val link: String = "",
    val linkType: String = "", // DOI, arXiv, GitHub, etc.
    val timestamp: Long = 0L
) 