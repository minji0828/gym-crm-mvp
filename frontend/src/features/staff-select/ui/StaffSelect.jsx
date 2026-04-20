import { useStaff } from "../../../app/providers/StaffProvider";

export default function StaffSelect() {
  const { staffEmail, setStaffEmail, staffOptions } = useStaff();

  return (
    <label className="tenant-select">
      <span>직원 선택</span>
      <select value={staffEmail} onChange={(event) => setStaffEmail(event.target.value)}>
        {staffOptions.map((staff) => (
          <option key={staff.email} value={staff.email}>
            {staff.name}
          </option>
        ))}
      </select>
    </label>
  );
}
