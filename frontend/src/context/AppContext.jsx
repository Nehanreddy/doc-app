import { createContext, useEffect, useState } from "react";
import { toast } from "react-toastify";
import axios from 'axios'

export const AppContext = createContext()

const AppContextProvider = (props) => {

    const currencySymbol = '₹'
    const backendUrl = import.meta.env.VITE_BACKEND_URL

    const [doctors, setDoctors] = useState([])
    const [token, setToken] = useState(localStorage.getItem('token') ? localStorage.getItem('token') : '')
    const [userData, setUserData] = useState(false)

    // Getting Doctors using API
    const getDoctosData = async () => {
        try {
            const { data } = await axios.get(backendUrl + '/api/doctor/list')
            console.log('Doctors response:', data)
            
            if (data.success) {
                setDoctors(data.doctors || [])
            } else {
                toast.error(data.message)
            }
        } catch (error) {
            console.log(error)
            toast.error(error.message)
            setDoctors([]) // Set empty array on error
        }
    }

    // Getting User Profile using API
    const loadUserProfileData = async () => {
        try {
            // ✅ ADD THIS CHECK
            if (!token) {
                console.log('No token available, skipping profile load')
                return
            }

            const { data } = await axios.get(backendUrl + '/api/user/get-profile', { 
                headers: { token } 
            })

            if (data.success) {
                setUserData(data.userData)
            } else {
                toast.error(data.message)
                // Clear invalid token
                localStorage.removeItem('token')
                setToken('')
            }
        } catch (error) {
            console.log(error)
            // Don't show error toast on initial load
            if (error.response?.status === 403 || error.response?.status === 401) {
                console.log('Auth error, clearing token')
                localStorage.removeItem('token')
                setToken('')
            } else {
                toast.error(error.message)
            }
        }
    }

    useEffect(() => {
        getDoctosData()
    }, [])

    useEffect(() => {
        if (token) {
            loadUserProfileData()
        } else {
            setUserData(false) // Clear user data when no token
        }
    }, [token])

    const value = {
        doctors, getDoctosData,
        currencySymbol,
        backendUrl,
        token, setToken,
        userData, setUserData, loadUserProfileData
    }

    return (
        <AppContext.Provider value={value}>
            {props.children}
        </AppContext.Provider>
    )
}

export default AppContextProvider
