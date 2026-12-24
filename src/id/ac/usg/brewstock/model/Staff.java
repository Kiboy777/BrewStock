package src.id.ac.usg.brewstock.model;

import java.io.Serializable;

public class Staff implements Printable, Serializable {
    private static final long serialVersionUID = 1L;

    private String staffId;
    private String name;
    private String role;

    public Staff(String staffId, String name, String role) {
        setStaffId(staffId);
        setName(name);
        setRole(role);
    }

    public String getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    public void setStaffId(String staffId) {
        String id = staffId == null ? "" : staffId.trim().toUpperCase();
        if (!id.matches("[A-Z0-9-]{3,10}")) {
            throw new IllegalArgumentException("ID Petugas harus 3-10 karakter huruf/angka: " + staffId);
        }
        this.staffId = id;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama petugas tidak boleh kosong");
        }
        this.name = name.trim();
    }

    public void setRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Peran petugas tidak boleh kosong");
        }
        this.role = role.trim();
    }

    @Override
    public String getSummary() {
        return staffId + " - " + name + " (" + role + ")";
    }
}