<template>
  <div class="container">
    <div class="header">
      <h1>Student Course Enrollment</h1>
      <div>
        <button @click="goBack" class="btn-secondary">Back to Courses</button>
        <button @click="logout" class="btn-secondary">Logout</button>
      </div>
    </div>

    <p class="student-info">Logged in Student ID: <strong>{{ studentId || 'Guest' }}</strong></p>

    <!-- Enroll Course Form -->
    <div class="card">
      <h3>Enroll in a Course</h3>
      <form @submit.prevent="enrollCourse" class="enroll-form">
        <select v-model="selectedCourseId" required>
          <option disabled value="">-- Select a Course --</option>
          <option v-for="course in availableCourses" :key="course.id" :value="course.id">
            {{ course.code }} - {{ course.title }}
          </option>
        </select>
        <button type="submit" class="btn-primary">Enroll</button>
      </form>
      <p v-if="message" class="status-msg">{{ message }}</p>
    </div>

    <!-- Enrolled Courses List -->
    <h2>My Enrolled Courses</h2>
    <table v-if="enrolledCourses.length > 0" class="course-table">
      <thead>
        <tr>
          <th>Enrollment / Course ID</th>
          <th>Student ID</th>
          <th>Course Info</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(item, index) in enrolledCourses" :key="index">
          <td>{{ item.courseId ?? item.id }}</td>
          <td>{{ item.studentId ?? studentId }}</td>
          <td>{{ item.courseTitle ?? item.title ?? ('Course ID: ' + (item.courseId ?? item.id)) }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else>No enrolled courses yet.</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const studentId = ref(localStorage.getItem('userId') || '')
const availableCourses = ref([])
const enrolledCourses = ref([])
const selectedCourseId = ref('')
const message = ref('')

const fetchAvailableCourses = async () => {
  try {
    const res = await fetch('http://localhost:8080/api/courses')
    if (res.ok && res.status !== 204) {
      availableCourses.value = await res.json()
    }
  } catch (err) {
    console.error('Failed to load available courses:', err)
  }
}

const fetchEnrolledCourses = async () => {
  if (!studentId.value) return
  try {
    const res = await fetch(`http://localhost:8080/api/enrollments?studentId=${encodeURIComponent(studentId.value)}`)
    if (res.ok && res.status !== 204) {
      enrolledCourses.value = await res.json()
    }
  } catch (err) {
    console.error('Failed to load enrolled courses:', err)
  }
}

const enrollCourse = async () => {
  message.value = ''
  if (!studentId.value) {
    message.value = 'Missing studentId in localStorage. Please log in again.'
    return
  }
  try {
    const res = await fetch('http://localhost:8080/api/enrollments', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        studentId: studentId.value,
        courseId: selectedCourseId.value
      })
    })
    if (res.ok) {
      message.value = 'Enrollment successful!'
      selectedCourseId.value = ''
      await fetchEnrolledCourses()
    } else {
      // Show the backend's reason (e.g. already enrolled) when it sends one
      const data = await res.json().catch(() => ({}))
      message.value = data.message || 'Failed to enroll in course.'
    }
  } catch (err) {
    message.value = 'Network error. Check backend connection.'
  }
}

const goBack = () => {
  // The student course page in this project is HelloWorld.vue at /helloworld
  router.push('/helloworld')
}

const logout = () => {
  localStorage.clear()
  router.push('/')
}

onMounted(async () => {
  await fetchAvailableCourses()
  await fetchEnrolledCourses()
})
</script>

<style scoped>
.container { max-width: 800px; margin: 20px auto; font-family: sans-serif; }
.header { display: flex; justify-content: space-between; align-items: center; }
.student-info { color: #555; margin-top: 8px; }
.card { background: #f9f9f9; padding: 15px; border-radius: 8px; margin: 20px 0; border: 1px solid #ddd; }
.enroll-form { display: flex; gap: 10px; }
.enroll-form select { padding: 8px; flex: 1; border: 1px solid #ccc; border-radius: 4px; }
.btn-primary { padding: 8px 16px; background: #42b883; color: white; border: none; border-radius: 4px; cursor: pointer; }
.btn-secondary { padding: 8px 16px; background: #666; color: white; border: none; border-radius: 4px; cursor: pointer; margin-left: 8px; }
.status-msg { color: #2c7a7b; font-weight: bold; margin-top: 10px; }
.course-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
.course-table th, .course-table td { border: 1px solid #ddd; padding: 10px; text-align: left; }
.course-table th { background-color: #f2f2f2; }
</style>
